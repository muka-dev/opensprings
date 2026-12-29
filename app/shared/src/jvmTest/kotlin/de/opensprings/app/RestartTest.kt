package de.opensprings.app

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

class RestartTest {
    private val dir = createTempDirectory("spring").toFile()
    private val db = File(dir, "spring.db")
    private val key = ByteArray(32) { (it * 7 + 3).toByte() }

    @Test
    fun `ohne gespeicherte Sitzung gibt es nichts fortzusetzen`(): Unit = runBlocking {
        assertNull(Spring.resume(diskStorage(db, key)))
    }

    @Test
    fun `nach dem Neustart ohne Passwort angemeldet, Altes und Neues lesbar`(): Unit = runBlocking {
        val annaToken = serverToken("anna", pwAnna)
        val roomId = createRoom(annaToken, invite = "@ben:localhost")
        val anna = Spring.login(testUrl, "anna", pwAnna, testStorage()).getOrThrow()

        val vorher = Spring.login(testUrl, "ben", pwBen, diskStorage(db, key)).getOrThrow()
        vorher.join(roomId).getOrThrow()
        anna.send(roomId, "vor dem Neustart")
        withTimeout(30.seconds) { vorher.messages(roomId).first { list -> list.any { it.text == "vor dem Neustart" } } }
        vorher.close()

        // Neustart: dieselbe Datei, derselbe Schlüssel, kein Passwort.
        val nachher = assertNotNull(Spring.resume(diskStorage(db, key)))
        try {
            assertEquals("@ben:localhost", nachher.userId)
            withTimeout(30.seconds) { nachher.messages(roomId).first { list -> list.any { it.text == "vor dem Neustart" } } }
            anna.send(roomId, "nach dem Neustart")
            withTimeout(30.seconds) { nachher.messages(roomId).first { list -> list.any { it.text == "nach dem Neustart" } } }
        } finally {
            nachher.close()
            anna.close()
        }
    }

    @Test
    fun `nach dem Abmelden gibt es nichts fortzusetzen`(): Unit = runBlocking {
        Spring.login(testUrl, "ben", pwBen, diskStorage(db, key)).getOrThrow().logout()
        assertNull(Spring.resume(diskStorage(db, key)))
    }

    @Test
    fun `die Datei ist verschluesselt und ohne den richtigen Schluessel wertlos`(): Unit = runBlocking {
        Spring.login(testUrl, "ben", pwBen, diskStorage(db, key)).getOrThrow().close()

        assertFalse(db.readBytes().decodeToString(0, 16).startsWith("SQLite format 3"))
        assertNull(Spring.resume(diskStorage(db, ByteArray(32) { 1 })))
    }
}
