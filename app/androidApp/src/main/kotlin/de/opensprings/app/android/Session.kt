package de.opensprings.app.android

import android.content.Context
import android.content.Intent
import de.opensprings.app.Inbox
import de.opensprings.app.Spring
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Die eine Sitzung der App. Oberfläche und Hintergrunddienst teilen sie sich,
 * denn zwei Sitzungen auf derselben Datenbank würden sich stören.
 */
object Session {
    val spring = MutableStateFlow<Spring?>(null)

    /** Der Raum, der gerade auf dem Bildschirm ist. Für ihn braucht es keine Mitteilung. */
    @Volatile var visibleRoom: String? = null
        private set

    /** Die neuesten Nachrichten für das Widget. Nur im Arbeitsspeicher, nie auf der Platte. */
    val inbox = Inbox()

    /** Merkt sich den Raum auf dem Bildschirm (null: keiner). Was dort ankam, gilt als gelesen. */
    fun show(context: Context, roomId: String?) {
        visibleRoom = roomId
        if (roomId != null) {
            inbox.read(roomId)
            NewsWidget.refresh(context)
        }
    }

    /** Ob die Oberfläche gerade zu sehen ist. Im Hintergrund gibt es für jeden Raum eine Mitteilung. */
    @Volatile var appVisible = false

    private val lock = Mutex()

    /** Liefert die laufende Sitzung oder setzt die gespeicherte fort. Null heißt: Es ist niemand angemeldet. */
    suspend fun ensure(context: Context): Spring? = lock.withLock {
        spring.value ?: Spring.resume(storage(context))?.also { started(context, it) }
    }

    suspend fun login(context: Context, url: String, user: String, password: String): Result<Spring> = lock.withLock {
        forgetDevice(context) // Reste einer alten Sitzung dürfen die neue nicht stören.
        Spring.login(url, user, password, storage(context)).onSuccess { started(context, it) }
    }

    suspend fun logout(context: Context) = lock.withLock {
        context.stopService(Intent(context, SpringService::class.java))
        runCatching { spring.value?.logout() }
        spring.value = null
        visibleRoom = null
        inbox.clear()
        NewsWidget.refresh(context)
        forgetDevice(context)
    }

    private fun started(context: Context, session: Spring) {
        spring.value = session
        // Der Dienst hält die Verbindung, auch wenn die App nicht offen ist. So kommen Mitteilungen ohne Google an.
        runCatching { context.startForegroundService(Intent(context, SpringService::class.java)) }
    }

    // Schlüssel holen und Datei öffnen gehört nicht auf den Faden der Oberfläche.
    private suspend fun storage(context: Context) = withContext(Dispatchers.IO) { deviceStorage(context) }
}
