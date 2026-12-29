package de.opensprings.app

import de.connect2x.trixnity.client.media.inMemory
import de.connect2x.trixnity.client.store.repository.room.room

// Zugang zum lokalen Testbrunnen. Passwörter kommen aus der Umgebung, nie aus dem Repo.
private fun env(name: String) =
    System.getenv(name)?.takeIf { it.isNotEmpty() } ?: error("$name fehlt, siehe README (Testbrunnen)")

val testUrl get() = env("OPENSPRINGS_TEST_URL")
val pwAnna get() = env("OPENSPRINGS_TEST_PW_ANNA")
val pwBen get() = env("OPENSPRINGS_TEST_PW_BEN")

fun testStorage() = Storage.memory()

/** Ablage in einer verschlüsselten Datei, so wie die App sie auf dem Gerät anlegt. */
fun diskStorage(file: java.io.File, key: ByteArray) = Storage(
    de.connect2x.trixnity.client.RepositoriesModule.room(
        androidx.room3.Room.databaseBuilder<de.connect2x.trixnity.client.store.repository.room.TrixnityRoomDatabase>(file.absolutePath)
            .setDriver(
                de.connect2x.sqlitenity.encrypted.driver.EncryptedSQLiteDriver(
                    de.connect2x.sqlitenity.encrypted.driver.EncryptionKey(key)
                )
            )
    ),
    de.connect2x.trixnity.client.MediaStoreModule.inMemory(),
)

// Rohzugriff auf den Testbrunnen, an der App vorbei: Raum vorbereiten und nachsehen, was der Server wirklich speichert.
private val http = java.net.http.HttpClient.newHttpClient()

private fun call(method: String, path: String, token: String?, body: String? = null): String {
    val request = java.net.http.HttpRequest.newBuilder(java.net.URI("$testUrl/_matrix/client/v3$path"))
        .method(method, java.net.http.HttpRequest.BodyPublishers.ofString(body ?: ""))
    if (token != null) request.header("Authorization", "Bearer $token")
    val response = http.send(request.build(), java.net.http.HttpResponse.BodyHandlers.ofString())
    if (response.statusCode() == 429) { // Der Brunnen bremst, zum Beispiel beim Anlegen vieler Räume: warten und noch einmal.
        Thread.sleep(Regex("\"retry_after_ms\":(\\d+)").find(response.body())?.groupValues?.get(1)?.toLong() ?: 5000)
        return call(method, path, token, body)
    }
    check(response.statusCode() == 200) { "$method $path: ${response.statusCode()} ${response.body()}" }
    return response.body()
}

private fun field(json: String, name: String) =
    Regex("\"$name\"\\s*:\\s*\"([^\"]+)\"").find(json)?.groupValues?.get(1) ?: error("$name fehlt in $json")

fun serverToken(user: String, password: String) = field(
    call("POST", "/login", null,
        """{"type":"m.login.password","identifier":{"type":"m.id.user","user":"$user"},"password":"$password"}"""),
    "access_token",
)

/** Legt einen privaten Raum an (auf dem Testbrunnen von Haus aus verschlüsselt) und lädt ein. */
fun createRoom(token: String, invite: String? = null) = field(
    call("POST", "/createRoom", token, """{"preset":"private_chat","invite":[${invite?.let { "\"$it\"" } ?: ""}]}"""),
    "room_id",
)

/** Legt einen offenen Raum mit Raumadresse an: Wer ein Konto auf dem Brunnen hat, darf ohne Einladung hinein. */
fun createOpenRoom(token: String, alias: String) =
    field(call("POST", "/createRoom", token, """{"preset":"public_chat","room_alias_name":"$alias"}"""), "room_id")

fun serverMembers(token: String, roomId: String) = call("GET", "/rooms/$roomId/joined_members", token)

fun serverTimeline(token: String, roomId: String) = call("GET", "/rooms/$roomId/messages?dir=b&limit=50", token)
