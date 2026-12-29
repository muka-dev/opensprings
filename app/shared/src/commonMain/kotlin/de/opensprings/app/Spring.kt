package de.opensprings.app

import de.connect2x.trixnity.client.CryptoDriverModule
import de.connect2x.trixnity.client.MatrixClient
import de.connect2x.trixnity.client.MediaStoreModule
import de.connect2x.trixnity.client.RepositoriesModule
import de.connect2x.trixnity.client.create
import de.connect2x.trixnity.client.cryptodriver.vodozemac.vodozemac
import de.connect2x.trixnity.clientserverapi.client.MatrixClientAuthProviderData
import de.connect2x.trixnity.clientserverapi.client.SyncState
import de.connect2x.trixnity.clientserverapi.client.classicLogin
import de.connect2x.trixnity.clientserverapi.model.authentication.IdentifierType
import de.connect2x.trixnity.client.flattenValues
import de.connect2x.trixnity.client.media.inMemory
import de.connect2x.trixnity.client.room
import de.connect2x.trixnity.client.store.repository.inMemory
import de.connect2x.trixnity.client.room.message.text
import de.connect2x.trixnity.client.room.toFlowList
import de.connect2x.trixnity.client.store.TimelineEvent
import de.connect2x.trixnity.client.store.membership
import de.connect2x.trixnity.core.model.RoomAliasId
import de.connect2x.trixnity.core.model.RoomId
import de.connect2x.trixnity.core.model.events.m.room.EncryptedMessageEventContent
import de.connect2x.trixnity.core.model.events.m.room.Membership
import de.connect2x.trixnity.core.model.events.m.room.RoomMessageEventContent
import io.ktor.http.Url
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withTimeout

/** Wo ein Gerät Sitzung, Schlüssel und Medien ablegt. Je Plattform verschieden. */
class Storage(val repositories: RepositoriesModule, val media: MediaStoreModule) {
    companion object {
        /** Hält alles nur im Arbeitsspeicher: Nach dem Beenden der App ist die Sitzung weg. */
        fun memory() = Storage(RepositoriesModule.inMemory(), MediaStoreModule.inMemory())
    }
}

/** Eine Textnachricht. [text] ist null, solange sie sich nicht entschlüsseln lässt. */
data class Message(val sender: String, val text: String?)

/** Eine neu eingetroffene Nachricht samt Raum, für Mitteilungen. */
data class Incoming(val roomId: String, val roomName: String?, val sender: String, val text: String)

/** Ein Raum aus der eigenen Liste. [invited] heißt: eingeladen, noch nicht beigetreten. */
data class RoomInfo(val id: String, val name: String?, val invited: Boolean)

/** Eine angemeldete Sitzung an einem Brunnen. */
@OptIn(ExperimentalCoroutinesApi::class)
class Spring private constructor(private val client: MatrixClient) {
    val userId: String get() = client.userId.full

    /** Räume, in denen man ist oder in die man eingeladen wurde. Aktualisiert sich laufend. */
    fun rooms(): Flow<List<RoomInfo>> =
        client.room.getAll().flattenValues().map { rooms ->
            rooms.filter { it.membership == Membership.JOIN || it.membership == Membership.INVITE }
                .map { RoomInfo(it.roomId.full, it.name?.explicitName, it.membership == Membership.INVITE) }
                .sortedBy { it.id }
        }

    /**
     * Tritt einem Raum bei. [room] ist eine Raum-ID (!…), eine Raumadresse (#…) oder ein Link darauf
     * (matrix.to, matrix:), wie er auch in einem QR-Code steht. Liefert die Raum-ID.
     */
    suspend fun join(room: String): Result<String> = runCatching {
        val target = requireNotNull(roomFromLink(room)) { "Das ist kein Raum: $room" }
        val roomId =
            if (target.startsWith("#")) client.api.room.joinRoom(RoomAliasId(target)).getOrThrow()
            else client.api.room.joinRoom(RoomId(target)).getOrThrow()
        withTimeout(30.seconds) { client.room.getById(roomId).first { it?.membership == Membership.JOIN } }
        roomId.full
    }

    /** Schreibt in den Raum. Ist der Raum verschlüsselt, verschlüsselt das SDK vor dem Senden. */
    suspend fun send(roomId: String, text: String) {
        client.room.sendMessage(RoomId(roomId)) { text(text) }
    }

    /** Die letzten Textnachrichten des Raums, älteste zuerst. Aktualisiert sich laufend. */
    fun messages(roomId: String, limit: Int = 50): Flow<List<Message>> =
        client.room.getLastTimelineEvents(RoomId(roomId))
            .toFlowList(MutableStateFlow(limit))
            .flatMapLatest { events -> if (events.isEmpty()) flowOf(emptyList()) else combine(events) { it.toList() } }
            .map { events -> events.reversed().mapNotNull(::toMessage) }

    /**
     * Neue Textnachrichten von anderen, ab jetzt, aus allen Räumen, schon entschlüsselt.
     * Gedacht für Mitteilungen. Eigene Nachrichten kommen hier nicht an.
     */
    fun incoming(): Flow<Incoming> =
        client.room.getTimelineEventsFromNowOn(decryptionTimeout = 30.seconds).mapNotNull { event ->
            val text = (event.content?.getOrNull() as? RoomMessageEventContent.TextBased.Text)?.body
            if (text == null || event.event.sender == client.userId) null
            else Incoming(event.event.roomId.full, client.room.getById(event.event.roomId).first()?.name?.explicitName,
                event.event.sender.full, text)
        }

    private fun toMessage(event: TimelineEvent): Message? {
        val content = event.content
        return when {
            // Noch nicht entschlüsselt oder nicht entschlüsselbar: zeigen, aber ohne Text.
            content == null || content.isFailure ->
                if (event.event.content is EncryptedMessageEventContent) Message(event.event.sender.full, null) else null
            else -> (content.getOrNull() as? RoomMessageEventContent.TextBased.Text)
                ?.let { Message(event.event.sender.full, it.body) }
        }
    }

    suspend fun close() = client.closeSuspending()

    /** Meldet dieses Gerät am Brunnen ab und beendet die Sitzung. Danach lässt sie sich nicht fortsetzen. */
    suspend fun logout() {
        client.logout()
        client.closeSuspending()
    }

    companion object {
        /**
         * Setzt die in [storage] gespeicherte Sitzung fort, ohne Passwort. Liefert null, wenn dort keine liegt
         * oder sie sich nicht öffnen lässt. Wartet nicht auf das Netz: Gespeichertes ist sofort lesbar.
         */
        suspend fun resume(storage: Storage): Spring? =
            MatrixClient.create(
                repositoriesModule = storage.repositories,
                mediaStoreModule = storage.media,
                cryptoDriverModule = CryptoDriverModule.vodozemac(),
            ).getOrNull()?.let { client ->
                client.startSync()
                Spring(client)
            }

        suspend fun login(baseUrl: String, user: String, password: String, storage: Storage): Result<Spring> =
            runCatching {
                val auth = MatrixClientAuthProviderData.classicLogin(
                    baseUrl = Url(baseUrl),
                    identifier = IdentifierType.User(user),
                    password = password,
                    initialDeviceDisplayName = "OpenSprings",
                ).getOrThrow()
                val client = MatrixClient.create(
                    repositoriesModule = storage.repositories,
                    mediaStoreModule = storage.media,
                    cryptoDriverModule = CryptoDriverModule.vodozemac(),
                    authProviderData = auth,
                ).getOrThrow()
                client.startSync()
                client.syncState.first { it == SyncState.RUNNING }
                Spring(client)
            }
    }
}
