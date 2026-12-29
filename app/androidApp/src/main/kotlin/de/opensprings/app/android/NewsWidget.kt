package de.opensprings.app.android

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import de.opensprings.app.Incoming

const val EXTRA_ROOM = "de.opensprings.app.ROOM"
private const val ACTION_QUIET = "de.opensprings.app.RUHE"

private val ROWS = listOf(
    Triple(R.id.row1, R.id.title1, R.id.text1),
    Triple(R.id.row2, R.id.title2, R.id.text2),
    Triple(R.id.row3, R.id.title3, R.id.text3),
    Triple(R.id.row4, R.id.title4, R.id.text4),
    Triple(R.id.row5, R.id.title5, R.id.text5),
    Triple(R.id.row6, R.id.title6, R.id.text6),
)

/** Wie viele Nachrichten in ein Widget dieser Höhe passen: Kopf rund 60 dp, jede Zeile rund 56 dp. */
fun rowsFor(heightDp: Int): Int = ((heightDp - 60) / 56).coerceIn(1, ROWS.size)

/** Öffnet die App in einem Raum, in dem man schon ist. Für das Widget und für Mitteilungen. */
fun openRoom(context: Context, roomId: String?, code: Int): PendingIntent = PendingIntent.getActivity(
    context, code, Intent(context, MainActivity::class.java).putExtra(EXTRA_ROOM, roomId),
    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
)

/** Das Bild des Widgets: die neuesten Nachrichten untereinander, so viele wie [rows] erlaubt, und der Schalter für die Ruhe. */
fun newsViews(context: Context, messages: List<Incoming>, quietUntil: Long?, rows: Int = 3): RemoteViews =
    RemoteViews(context.packageName, R.layout.widget_news).apply {
        setTextViewText(R.id.quiet, Quiet.label(quietUntil))
        setOnClickPendingIntent(
            R.id.quiet,
            PendingIntent.getBroadcast(
                context, 0, Intent(context, NewsWidget::class.java).setAction(ACTION_QUIET), PendingIntent.FLAG_IMMUTABLE
            ),
        )
        setOnClickPendingIntent(R.id.head, openRoom(context, null, 100))
        setViewVisibility(R.id.empty, if (messages.isEmpty()) View.VISIBLE else View.GONE)
        ROWS.forEachIndexed { index, (row, title, text) ->
            val message = messages.getOrNull(index).takeIf { index < rows }
            setViewVisibility(row, if (message == null) View.GONE else View.VISIBLE)
            if (message != null) {
                val sender = message.sender.substringBefore(':').removePrefix("@")
                setTextViewText(title, message.roomName?.let { "$it · $sender" } ?: sender)
                setTextViewText(text, message.text)
                setOnClickPendingIntent(row, openRoom(context, message.roomId, 101 + index))
            }
        }
    }

/** Das Nachrichten-Widget für den Startbildschirm. */
class NewsWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refresh(context)

    // Das Widget wurde größer oder kleiner gezogen: Es passen mehr oder weniger Nachrichten hinein.
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) =
        refresh(context)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_QUIET) {
            Quiet.toggle(context)
            refresh(context)
        } else super.onReceive(context, intent)
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, NewsWidget::class.java))
            for (id in ids) {
                // Im Hochformat gilt die größte gemeldete Höhe. Fehlt die Angabe, bleibt es bei drei Zeilen.
                val height = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 230)
                manager.updateAppWidget(id, newsViews(context, Session.inbox.latest.value, Quiet.until(context), rowsFor(height)))
            }
        }
    }
}
