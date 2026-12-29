package de.opensprings.app

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RoomLinkTest {
    @Test
    fun `Raumadresse und Raum-ID bleiben, wie sie sind`() {
        assertEquals("#garten:springs.cloudheimat.de", roomFromLink("#garten:springs.cloudheimat.de"))
        assertEquals("!abc:springs.cloudheimat.de", roomFromLink(" !abc:springs.cloudheimat.de \n"))
        // Neuere Räume haben eine ID ohne Servernamen.
        assertEquals("!31hneApxJ_1o-63DmFrpeqnk", roomFromLink("!31hneApxJ_1o-63DmFrpeqnk"))
        assertEquals("!31hneApxJ_1o-63DmFrpeqnk", roomFromLink("matrix:roomid/31hneApxJ_1o-63DmFrpeqnk"))
    }

    @Test
    fun `matrix-to-Link, auch mit Prozentzeichen und via`() {
        assertEquals("#garten:springs.cloudheimat.de", roomFromLink("https://matrix.to/#/#garten:springs.cloudheimat.de"))
        assertEquals("#garten:springs.cloudheimat.de", roomFromLink("https://matrix.to/#/%23garten%3Asprings.cloudheimat.de?via=springs.cloudheimat.de"))
        assertEquals("!abc:springs.cloudheimat.de", roomFromLink("https://matrix.to/#/!abc:springs.cloudheimat.de?via=x.de"))
    }

    @Test
    fun `matrix-Adresse nach dem Standard`() {
        assertEquals("#garten:springs.cloudheimat.de", roomFromLink("matrix:r/garten:springs.cloudheimat.de"))
        assertEquals("!abc:springs.cloudheimat.de", roomFromLink("matrix:roomid/abc:springs.cloudheimat.de?action=join"))
        assertEquals("#gärten:springs.cloudheimat.de", roomFromLink("matrix:r/g%C3%A4rten:springs.cloudheimat.de"))
    }

    @Test
    fun `alles andere ist kein Raum`() {
        assertNull(roomFromLink(""))
        assertNull(roomFromLink("https://example.org/irgendwas"))
        assertNull(roomFromLink("https://matrix.to/#/@anna:springs.cloudheimat.de"))
        assertNull(roomFromLink("matrix:u/anna:springs.cloudheimat.de"))
        assertNull(roomFromLink("#ohne-server"))
        assertNull(roomFromLink("!"))
        // Unsichtbare Zeichen, die die Schreibrichtung drehen, sind nicht erlaubt.
        assertNull(roomFromLink("#garten\u202Eed.x:springs.cloudheimat.de"))
        assertNull(roomFromLink("matrix:r/garten%E2%80%AE:springs.cloudheimat.de"))
    }

    @Test
    fun `der Link zu einem Raum fuehrt wieder zum selben Raum`() {
        assertEquals("matrix:r/garten:springs.cloudheimat.de", roomLink("#garten:springs.cloudheimat.de"))
        assertEquals("matrix:roomid/abc:springs.cloudheimat.de", roomLink("!abc:springs.cloudheimat.de"))
        assertEquals("!abc:springs.cloudheimat.de", roomFromLink(roomLink("!abc:springs.cloudheimat.de")))
    }

    @Test
    fun `Einladungslink des Brunnens, den auch ein Browser oeffnen kann`() {
        assertEquals("https://springs.cloudheimat.de/einladen#%23garten:springs.cloudheimat.de",
            inviteLink("@anna:springs.cloudheimat.de", "#garten:springs.cloudheimat.de"))
        assertEquals("https://springs.cloudheimat.de/einladen#!31hneApxJ_1o-63DmFrpeqnk",
            inviteLink("@anna:springs.cloudheimat.de", "!31hneApxJ_1o-63DmFrpeqnk"))
        assertEquals("#garten:springs.cloudheimat.de",
            roomFromLink("https://springs.cloudheimat.de/einladen#%23garten:springs.cloudheimat.de"))
        assertEquals("!31hneApxJ_1o-63DmFrpeqnk",
            roomFromLink(inviteLink("@anna:springs.cloudheimat.de", "!31hneApxJ_1o-63DmFrpeqnk")))
        // Ohne Raum dahinter ist es kein Raum, und eine Person ist auch keiner.
        assertNull(roomFromLink("https://springs.cloudheimat.de/einladen"))
        assertNull(roomFromLink("https://springs.cloudheimat.de/einladen#@anna:springs.cloudheimat.de"))
    }
}
