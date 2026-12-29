package de.opensprings.app

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class SpringTest {
    @Test
    fun `anmelden mit richtigem Passwort liefert die eigene Adresse`(): Unit = runBlocking {
        val anna = Spring.login(testUrl, "anna", pwAnna, testStorage()).getOrThrow()
        try {
            assertEquals("@anna:localhost", anna.userId)
        } finally {
            anna.close()
        }
    }

    @Test
    fun `anmelden mit falschem Passwort scheitert ohne Absturz`(): Unit = runBlocking {
        val result = Spring.login(testUrl, "anna", "falsch", testStorage())
        assertTrue(result.isFailure)
    }
}
