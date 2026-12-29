package de.opensprings.app.android

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Was der Brunnen über die angebotene App-Datei sagt. */
data class Remote(val modified: Long, val etag: String?)

/** Die App-Datei liegt auf dem eigenen Brunnen. Immer über HTTPS. */
fun updateUrl(userId: String): String = "https://" + userId.substringAfter(':') + "/opensprings.apk"

/**
 * Lohnt es, die Datei zu laden? Nur wenn sie jünger ist als die eigene Installation
 * und nicht schon einmal geladen und für nicht neuer befunden wurde ([examined] ist deren Kennung).
 */
fun worthFetching(remote: Remote, installedAt: Long, examined: String?): Boolean =
    remote.modified > installedAt && (remote.etag == null || remote.etag != examined)

/** Angeboten wird nur dieselbe App in höherer Fassung. Die Signatur prüft Android beim Installieren. */
fun isUpdate(packageName: String, versionCode: Long, ownPackage: String, ownVersionCode: Long): Boolean =
    packageName == ownPackage && versionCode > ownVersionCode

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object Current : UpdateState
    data class Ready(val version: String) : UpdateState
    data object Failed : UpdateState
}

private const val MAX_BYTES = 200L * 1024 * 1024
private const val UPDATE_NOTIFICATION = 2

/**
 * Aktualisierung ohne Store: Die App sieht am eigenen Brunnen nach, lädt eine neuere Fassung und gibt sie
 * Android zum Installieren. Android nimmt sie nur an, wenn sie mit demselben Schlüssel signiert ist wie die
 * installierte App und eine höhere Fassung hat. Der Brunnen allein kann der App also nichts unterschieben.
 */
object Updater {
    val state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    private val lock = Mutex()

    private fun prefs(context: Context) = context.getSharedPreferences("update", Context.MODE_PRIVATE)
    private fun file(context: Context) = File(context.cacheDir, "update.apk")

    /** Automatisch nachsehen und installieren. Von Haus aus aus. */
    fun auto(context: Context): Boolean = prefs(context).getBoolean("auto", false)
    fun setAuto(context: Context, on: Boolean) = prefs(context).edit().putBoolean("auto", on).apply()

    /** Sieht nach, lädt bei Bedarf und meldet in [state], ob eine neuere Fassung bereitliegt. */
    suspend fun check(context: Context, userId: String) = lock.withLock {
        state.value = UpdateState.Checking
        state.value = withContext(Dispatchers.IO) {
            runCatching { fetch(context, URL(updateUrl(userId))) }.getOrElse { UpdateState.Failed }
        }
    }

    private fun fetch(context: Context, url: URL): UpdateState {
        val own = context.packageManager.getPackageInfo(context.packageName, 0)
        val head = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "HEAD"; instanceFollowRedirects = false; connectTimeout = 15_000; readTimeout = 15_000
        }
        val remote = try {
            if (head.responseCode != 200) return UpdateState.Current // Der Brunnen bietet keine App an.
            Remote(head.lastModified, head.getHeaderField("ETag"))
        } finally { head.disconnect() }
        if (!worthFetching(remote, own.lastUpdateTime, prefs(context).getString("examined", null))) return UpdateState.Current

        val target = file(context)
        val get = (url.openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false; connectTimeout = 15_000; readTimeout = 60_000
        }
        try {
            if (get.responseCode != 200 || get.contentLengthLong > MAX_BYTES) return UpdateState.Failed
            get.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        total += n
                        if (total > MAX_BYTES) return UpdateState.Failed
                        output.write(buffer, 0, n)
                    }
                }
            }
        } finally { get.disconnect() }

        val offered = context.packageManager.getPackageArchiveInfo(target.path, 0)
        if (offered != null && isUpdate(offered.packageName, offered.longVersionCode, own.packageName, own.longVersionCode)) {
            return UpdateState.Ready(offered.versionName ?: offered.longVersionCode.toString())
        }
        // Nicht neuer: merken, damit dieselbe Datei nicht noch einmal geladen wird.
        target.delete()
        prefs(context).edit().putString("examined", remote.etag).apply()
        return UpdateState.Current
    }

    /**
     * Übergibt die geladene Fassung an Android. Beim ersten Mal fragt Android nach. Hat die App sich schon einmal
     * selbst aktualisiert, darf Android ab Version 12 ohne Nachfrage installieren.
     */
    suspend fun install(context: Context) = lock.withLock {
        withContext(Dispatchers.IO) {
            runCatching {
                val apk = file(context)
                val installer = context.packageManager.packageInstaller
                val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                    setAppPackageName(context.packageName)
                    if (Build.VERSION.SDK_INT >= 31) setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }
                val id = installer.createSession(params)
                installer.openSession(id).use { session ->
                    session.openWrite("opensprings", 0, apk.length()).use { out ->
                        apk.inputStream().use { it.copyTo(out) }
                        session.fsync(out)
                    }
                    // Android füllt das Ergebnis in diesen Intent, darum muss er veränderbar sein. Er geht nur an unseren Empfänger.
                    val result = PendingIntent.getBroadcast(
                        context, id, Intent(context, UpdateReceiver::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
                    )
                    session.commit(result.intentSender)
                }
            }.onFailure { state.value = UpdateState.Failed }
        }
    }
}

/** Nimmt das Ergebnis der Installation entgegen. Nur Android selbst erreicht diesen Empfänger. */
class UpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                else @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_INTENT)
                // Ist die App offen, erscheint Androids Nachfrage sofort. Sonst erinnert eine Mitteilung daran.
                if (Session.appVisible && confirm != null) {
                    context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } else {
                    val notification = Notification.Builder(context, CHANNEL_STATUS)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle("Neue Fassung von OpenSprings")
                        .setContentText("Tippen und unter „App“ installieren.")
                        .setContentIntent(openRoom(context, null, 200))
                        .setAutoCancel(true)
                        .build()
                    context.getSystemService(NotificationManager::class.java).notify(UPDATE_NOTIFICATION, notification)
                }
            }
            PackageInstaller.STATUS_SUCCESS -> Updater.state.value = UpdateState.Current
            else -> Updater.state.value = UpdateState.Failed
        }
    }
}

/** Nach einer Aktualisierung oder einem Neustart des Geräts: die Verbindung zum Brunnen wieder aufnehmen. */
class StartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED || intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Der Dienst setzt die Sitzung selbst fort und beendet sich, wenn niemand angemeldet ist.
            runCatching { context.startForegroundService(Intent(context, SpringService::class.java)) }
        }
    }
}
