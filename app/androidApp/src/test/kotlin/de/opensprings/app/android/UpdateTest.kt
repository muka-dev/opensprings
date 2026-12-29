package de.opensprings.app.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateTest {
    private val installiert = 1_000_000L

    @Test
    fun `eine Datei, die aelter ist als die Installation, wird nicht geladen`() {
        assertFalse(worthFetching(Remote(modified = installiert - 1, etag = "a"), installiert, examined = null))
    }

    @Test
    fun `eine neuere Datei wird geladen, aber dieselbe nicht zweimal`() {
        val neu = Remote(modified = installiert + 1, etag = "b")
        assertTrue(worthFetching(neu, installiert, examined = null))
        assertFalse(worthFetching(neu, installiert, examined = "b"))
        assertTrue(worthFetching(neu.copy(etag = "c"), installiert, examined = "b"))
    }

    @Test
    fun `ohne Angaben vom Server wird nichts geladen`() {
        assertFalse(worthFetching(Remote(modified = 0, etag = null), installiert, examined = null))
    }

    @Test
    fun `angeboten wird nur dieselbe App in hoeherer Fassung`() {
        assertTrue(isUpdate("de.opensprings.app", 7, "de.opensprings.app", 6))
        assertFalse(isUpdate("de.opensprings.app", 6, "de.opensprings.app", 6))
        assertFalse(isUpdate("de.opensprings.app", 5, "de.opensprings.app", 6))
        assertFalse(isUpdate("de.andere.app", 99, "de.opensprings.app", 6))
    }

    @Test
    fun `die Adresse der Aktualisierung ist der eigene Brunnen, immer verschluesselt`() {
        assertEquals("https://springs.cloudheimat.de/opensprings.apk", updateUrl("@anna:springs.cloudheimat.de"))
    }
}
