package de.opensprings.app.android

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import de.opensprings.app.Incoming
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val CHANNEL_STATUS = "status"
private const val CHANNEL_MESSAGES = "messages"
private const val STATUS_ID = 1

/**
 * Hält die Verbindung zum Brunnen, solange jemand angemeldet ist, und zeigt neue Nachrichten als Mitteilung.
 * Kommt ohne Google-Dienste aus. Der Preis: eine dauerhafte kleine Mitteilung und etwas Akku.
 */
class SpringService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_STATUS, "Verbindung", NotificationManager.IMPORTANCE_MIN)
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_MESSAGES, "Nachrichten", NotificationManager.IMPORTANCE_HIGH)
        )
        val status = Notification.Builder(this, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Verbunden mit dem Brunnen")
            .setContentIntent(openApp())
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(STATUS_ID, status, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(STATUS_ID, status)
        }

        scope.launch {
            val spring = Session.ensure(applicationContext)
            if (spring == null) {
                stopSelf()
                return@launch
            }
            // Wer es eingeschaltet hat: zweimal am Tag nach einer neuen Fassung sehen und sie installieren.
            launch {
                while (true) {
                    if (Updater.auto(this@SpringService)) {
                        Updater.check(this@SpringService, spring.userId)
                        if (Updater.state.value is UpdateState.Ready) Updater.install(this@SpringService)
                    }
                    delay(12 * 60 * 60 * 1000L)
                }
            }
            spring.incoming().collect {
                if (Session.appVisible && it.roomId == Session.visibleRoom) return@collect
                Session.inbox.add(it)
                NewsWidget.refresh(this@SpringService)
                // Bei „Ruhe bis morgen“ steht die Nachricht nur im Widget, es klingelt nichts.
                if (Quiet.until(this@SpringService) == null) show(manager, it)
            }
        }
    }

    private fun show(manager: NotificationManager, message: Incoming) {
        val notification = Notification.Builder(this, CHANNEL_MESSAGES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(message.roomName ?: message.sender)
            .setContentText(if (message.roomName == null) message.text else "${message.sender}: ${message.text}")
            .setContentIntent(openRoom(this, message.roomId, message.roomId.hashCode()))
            // Auf dem Sperrbildschirm steht nur, dass etwas kam, nicht der Text.
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .build()
        // Eine Mitteilung je Raum: Die neueste ersetzt die vorige.
        manager.notify(message.roomId.hashCode(), notification)
    }

    private fun openApp() = PendingIntent.getActivity(
        this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
    )

    // Wird der Dienst vom System beendet, startet es ihn wieder, und er setzt die Sitzung selbst fort.
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
