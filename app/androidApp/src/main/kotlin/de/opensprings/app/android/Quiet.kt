package de.opensprings.app.android

import android.content.Context
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** Ruhe endet am nächsten Morgen um sieben, nach der Uhr des Geräts. */
fun quietEnd(now: ZonedDateTime): ZonedDateTime {
    val seven = now.toLocalDate().atTime(7, 0).atZone(now.zone)
    return if (now.isBefore(seven)) seven else seven.plusDays(1)
}

/**
 * Ruhe bis morgen: Nachrichten kommen weiter an und stehen im Widget, aber es klingelt nichts.
 * Gemerkt wird nur der Zeitpunkt, an dem die Ruhe endet.
 */
object Quiet {
    private fun prefs(context: Context) = context.getSharedPreferences("ruhe", Context.MODE_PRIVATE)

    /** Bis wann Ruhe ist, in Millisekunden, oder null. */
    fun until(context: Context, now: Long = System.currentTimeMillis()): Long? =
        prefs(context).getLong("bis", 0).takeIf { it > now }

    fun toggle(context: Context, now: ZonedDateTime = ZonedDateTime.now()) {
        val end = if (until(context, now.toInstant().toEpochMilli()) == null) quietEnd(now).toInstant().toEpochMilli() else 0
        prefs(context).edit().putLong("bis", end).apply()
    }

    fun label(until: Long?, zone: ZoneId = ZoneId.systemDefault()): String =
        if (until == null) "Ruhe bis morgen"
        else "Ruhe bis " + DateTimeFormatter.ofPattern("H:mm").format(Instant.ofEpochMilli(until).atZone(zone)) + " · beenden"
}
