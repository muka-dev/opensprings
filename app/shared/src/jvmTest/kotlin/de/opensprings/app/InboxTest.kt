package de.opensprings.app

import kotlin.test.Test
import kotlin.test.assertEquals

class InboxTest {
    private fun von(room: String, text: String) = Incoming(room, "Raum $room", "@ben:springs.cloudheimat.de", text)

    @Test
    fun `das Neueste steht oben, mehrere Nachrichten aus einem Raum stapeln sich`() {
        val inbox = Inbox(size = 3)
        inbox.add(von("!a", "eins"))
        inbox.add(von("!b", "zwei"))
        inbox.add(von("!a", "drei"))
        assertEquals(listOf("drei", "zwei", "eins"), inbox.latest.value.map { it.text })
    }

    @Test
    fun `mehr als der Platz reicht faellt hinten heraus`() {
        val inbox = Inbox(size = 2)
        listOf("!a", "!b", "!c").forEach { inbox.add(von(it, "aus $it")) }
        assertEquals(listOf("!c", "!b"), inbox.latest.value.map { it.roomId })
    }

    @Test
    fun `ein gelesener Raum verschwindet, abmelden leert alles`() {
        val inbox = Inbox()
        inbox.add(von("!a", "eins"))
        inbox.add(von("!b", "zwei"))
        inbox.add(von("!a", "drei"))
        inbox.read("!a")
        assertEquals(listOf("!b"), inbox.latest.value.map { it.roomId })
        inbox.clear()
        assertEquals(emptyList(), inbox.latest.value)
    }
}
