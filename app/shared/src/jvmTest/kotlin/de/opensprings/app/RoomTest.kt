package de.opensprings.app

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

class RoomTest {
    private lateinit var anna: Spring
    private lateinit var ben: Spring

    // Räume einmal für alle Tests anlegen: Der Brunnen bremst, wenn man viele Räume kurz hintereinander anlegt.
    companion object {
        val annaToken by lazy { serverToken("anna", pwAnna) }
        val roomId by lazy { createRoom(annaToken, invite = "@ben:localhost") }
        val fremderRaum by lazy { createRoom(annaToken) }
        val einladung by lazy { createRoom(annaToken, invite = "@ben:localhost") }
    }

    @BeforeTest
    fun setUp(): Unit = runBlocking {
        anna = Spring.login(testUrl, "anna", pwAnna, testStorage()).getOrThrow()
        ben = Spring.login(testUrl, "ben", pwBen, testStorage()).getOrThrow()
    }

    @AfterTest
    fun tearDown(): Unit = runBlocking {
        anna.close()
        ben.close()
    }

    @Test
    fun `ben tritt dem Raum bei, in den er eingeladen ist`(): Unit = runBlocking {
        ben.join(roomId).getOrThrow()
        assertContains(serverMembers(annaToken, roomId), "@ben:localhost")
    }

    @Test
    fun `ben sieht die Einladung und nach dem Beitritt den Raum`(): Unit = runBlocking {
        val raum = einladung
        withTimeout(30.seconds) { ben.rooms().first { list -> list.any { it.id == raum && it.invited } } }
        ben.join(raum).getOrThrow()
        withTimeout(30.seconds) { ben.rooms().first { list -> list.any { it.id == raum && !it.invited } } }
    }

    @Test
    fun `ben wird ueber Neues von anderen benachrichtigt, nicht ueber Eigenes`(): Unit = runBlocking {
        ben.join(roomId).getOrThrow()
        val neues = async { withTimeout(30.seconds) { ben.incoming().first() } }
        delay(1.seconds) // der Lauscher muss stehen, bevor geschrieben wird
        ben.send(roomId, "von mir selbst")
        anna.send(roomId, "Probe fuer die Glocke")

        val nachricht = neues.await()
        assertEquals(roomId, nachricht.roomId)
        assertEquals("@anna:localhost", nachricht.sender)
        assertEquals("Probe fuer die Glocke", nachricht.text)
    }

    @Test
    fun `ben tritt einem offenen Raum ueber einen Link bei`(): Unit = runBlocking {
        val alias = "garten" + System.nanoTime()
        val offen = createOpenRoom(annaToken, alias)
        assertEquals(offen, ben.join("https://matrix.to/#/%23$alias%3Alocalhost?via=localhost").getOrThrow())
        assertContains(serverMembers(annaToken, offen), "@ben:localhost")
    }

    @Test
    fun `ein Link, der keinen Raum meint, scheitert ohne Absturz`(): Unit = runBlocking {
        assertFalse(ben.join("https://example.org/irgendwas").isSuccess)
    }

    @Test
    fun `beitreten ohne Einladung scheitert ohne Absturz`(): Unit = runBlocking {
        assertFalse(ben.join(fremderRaum).isSuccess)
    }

    @Test
    fun `beide lesen im Klartext, der Server sieht nur Verschluesseltes`(): Unit = runBlocking {
        ben.join(roomId).getOrThrow()

        anna.send(roomId, "Das Wasser ist da")
        withTimeout(30.seconds) {
            ben.messages(roomId).first { list -> list.any { it.sender == "@anna:localhost" && it.text == "Das Wasser ist da" } }
        }

        ben.send(roomId, "Danke, ich schoepfe")
        withTimeout(30.seconds) {
            anna.messages(roomId).first { list -> list.any { it.sender == "@ben:localhost" && it.text == "Danke, ich schoepfe" } }
        }

        val server = serverTimeline(annaToken, roomId)
        assertContains(server, "m.room.encrypted")
        assertFalse("Das Wasser ist da" in server)
        assertFalse("Danke, ich schoepfe" in server)
    }
}
