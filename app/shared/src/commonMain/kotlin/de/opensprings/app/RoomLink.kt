package de.opensprings.app

/**
 * Liest aus einem Link, einem QR-Code-Inhalt oder einer getippten Adresse den Raum heraus:
 * als Raumadresse (#name:server) oder Raum-ID (!id:server). Null, wenn kein Raum gemeint ist.
 */
fun roomFromLink(text: String): String? {
    val input = text.trim()
    val candidate = when {
        input.startsWith("https://matrix.to/#/") -> decode(input.removePrefix("https://matrix.to/#/").substringBefore('?'))
        input.startsWith("matrix:r/") -> "#" + decode(input.removePrefix("matrix:r/").substringBefore('?'))
        input.startsWith("matrix:roomid/") -> "!" + decode(input.removePrefix("matrix:roomid/").substringBefore('?'))
        input.startsWith("https://") && "/einladen#" in input -> decode(input.substringAfter("/einladen#"))
        else -> input
    }
    // Eine Raumadresse braucht den Server (#name:server). Eine Raum-ID nicht: Neuere Räume haben keine mehr.
    // Unsichtbare Steuerzeichen (etwa zum Umdrehen der Schreibrichtung) könnten die Rückfrage vor dem Beitritt täuschen.
    val isRoom = candidate.none { it.isWhitespace() || it == '/' || it.isISOControl() || it.category == CharCategory.FORMAT } && when {
        candidate.startsWith("#") -> ':' in candidate.drop(2)
        candidate.startsWith("!") -> candidate.length > 1
        else -> false
    }
    return candidate.takeIf { isRoom }
}

/** Der Link zu einem Raum nach dem Matrix-Standard, zum Teilen oder für einen QR-Code. */
fun roomLink(room: String): String =
    if (room.startsWith("#")) "matrix:r/" + room.drop(1) else "matrix:roomid/" + room.drop(1)

/**
 * Der Einladungslink zum Weitergeben: eine Seite auf dem eigenen Brunnen. Mit der App führt sie in den Raum,
 * ohne App bietet sie passende Apps zum Herunterladen an. Der Raum steht hinter dem #, den sieht der Server nicht.
 */
fun inviteLink(userId: String, room: String): String =
    "https://" + userId.substringAfter(':') + "/einladen#" + room.replace("#", "%23")

private fun decode(value: String) =
    // Mehrere %-Bytes hintereinander gehören zusammen: Ein Umlaut besteht aus zweien.
    Regex("(%[0-9A-Fa-f]{2})+").replace(value) { match ->
        match.value.split('%').drop(1).map { it.toInt(16).toByte() }.toByteArray().decodeToString()
    }
