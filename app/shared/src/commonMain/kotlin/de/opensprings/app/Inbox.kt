package de.opensprings.app

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Die neuesten Nachrichten von anderen, die neueste zuerst, auch mehrere aus einem Raum. Gedacht für das Widget.
 * Liegt nur im Arbeitsspeicher: Entschlüsselter Text wird nirgends zusätzlich abgelegt.
 */
class Inbox(private val size: Int = 6) {
    private val state = MutableStateFlow(emptyList<Incoming>())
    val latest: StateFlow<List<Incoming>> = state

    fun add(message: Incoming) = state.update { old -> (listOf(message) + old).take(size) }

    /** Der Raum wurde geöffnet, seine Nachrichten sind gelesen. */
    fun read(roomId: String) = state.update { old -> old.filter { it.roomId != roomId } }

    fun clear() = state.update { emptyList() }
}
