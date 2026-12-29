package de.opensprings.app.android

import android.content.Context
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import android.graphics.Bitmap
import android.graphics.Canvas
import java.io.File
import de.opensprings.app.Incoming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class WidgetTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val berlin = ZoneId.of("Europe/Berlin")

    private fun render(messages: List<Incoming>, quietUntil: Long?, heightDp: Int = 230): View {
        val view = newsViews(context, messages, quietUntil, rowsFor(heightDp)).apply(context, FrameLayout(context))
        val d = context.resources.displayMetrics.density
        view.measure(
            View.MeasureSpec.makeMeasureSpec((340 * d).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((heightDp * d).toInt(), View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        return view
    }

    private fun save(view: View, name: String) {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File("build/screens").apply { mkdirs() }.resolve(name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun View.text(id: Int) = findViewById<TextView>(id).text.toString()

    @Test
    fun `mehrere Nachrichten stapeln sich, so viele wie in die Hoehe passen`() {
        val messages = listOf("fünf", "vier", "drei", "zwei", "eins").map {
            Incoming("!a", "Garten am Mittwoch", "@ben:springs.cloudheimat.de", it)
        }
        // Klein: Kopf und eine Zeile. Mittel: drei. Groß: alle fünf.
        assertEquals(1, rowsFor(110))
        assertEquals(3, rowsFor(230))
        assertEquals(6, rowsFor(600))
        val mittel = render(messages, null, 230)
        save(mittel, "12-widget-stapel.png")
        assertEquals("fünf", mittel.text(R.id.text1))
        assertEquals("drei", mittel.text(R.id.text3))
        assertEquals(View.GONE, mittel.findViewById<View>(R.id.row4).visibility)
        val gross = render(messages, null, 400)
        assertEquals("eins", gross.text(R.id.text5))
        assertEquals(View.GONE, gross.findViewById<View>(R.id.row6).visibility)
    }

    @Test
    fun `das Widget zeigt Raum und Absender`() {
        val view = render(
            listOf(
                Incoming("!a", "Garten am Mittwoch", "@ben:springs.cloudheimat.de", "Danke. Ich gieße vorher."),
                Incoming("!b", null, "@nila:springs.cloudheimat.de", "Der neue Brunnen ist offen."),
            ),
            null,
        )
        save(view, "6-widget.png")
        assertEquals("Garten am Mittwoch · ben", view.text(R.id.title1))
        assertEquals("Danke. Ich gieße vorher.", view.text(R.id.text1))
        assertEquals("nila", view.text(R.id.title2))
        assertEquals(View.GONE, view.findViewById<View>(R.id.row3).visibility)
        assertEquals(View.GONE, view.findViewById<View>(R.id.empty).visibility)
        assertEquals("Ruhe bis morgen", view.text(R.id.quiet))
    }

    @Test
    fun `ohne Nachrichten sagt das Widget das, und die Ruhe zeigt ihr Ende`() {
        val until = ZonedDateTime.of(2026, 12, 30, 7, 0, 0, 0, berlin).toInstant().toEpochMilli()
        val view = render(emptyList(), until)
        save(view, "7-widget-ruhe.png")
        assertEquals(View.VISIBLE, view.findViewById<View>(R.id.empty).visibility)
        assertEquals(View.GONE, view.findViewById<View>(R.id.row1).visibility)
        assertEquals("Ruhe bis 7:00 · beenden", Quiet.label(until, berlin))
    }

    @Test
    @Config(sdk = [35], qualifiers = "w411dp-h891dp-night-xxhdpi")
    fun `das Widget gibt es auch dunkel`() {
        val view = render(listOf(Incoming("!a", "Garten am Mittwoch", "@ben:springs.cloudheimat.de", "Danke. Ich gieße vorher.")), null)
        save(view, "11-widget-dunkel.png")
        assertEquals("Danke. Ich gieße vorher.", view.text(R.id.text1))
    }

    @Test
    fun `Ruhe endet am naechsten Morgen um sieben`() {
        val abends = ZonedDateTime.of(2026, 12, 29, 22, 15, 0, 0, berlin)
        assertEquals(ZonedDateTime.of(2026, 12, 30, 7, 0, 0, 0, berlin), quietEnd(abends))
        val nachts = ZonedDateTime.of(2026, 12, 30, 2, 0, 0, 0, berlin)
        assertEquals(ZonedDateTime.of(2026, 12, 30, 7, 0, 0, 0, berlin), quietEnd(nachts))
    }

    @Test
    fun `der Schalter stellt Ruhe an und wieder aus`() {
        val now = ZonedDateTime.of(2026, 12, 29, 22, 15, 0, 0, berlin)
        val ms = now.toInstant().toEpochMilli()
        assertNull(Quiet.until(context, ms))
        Quiet.toggle(context, now)
        assertEquals(quietEnd(now).toInstant().toEpochMilli(), Quiet.until(context, ms))
        // Nach sieben ist die Ruhe von selbst vorbei.
        assertNull(Quiet.until(context, quietEnd(now).toInstant().toEpochMilli() + 1))
        Quiet.toggle(context, now)
        assertNull(Quiet.until(context, ms))
    }
}
