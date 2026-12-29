# Bedrohungsmodell OpenSprings-App

Stand 2026-12-29, Fassung 0.5.0. Geschrieben aus dem Code heraus, nicht von außen geprüft. Kein Ersatz für eine unabhängige Sicherheitsprüfung, keine Aussage zur Rechtskonformität.

## Was geschützt wird

1. Inhalt der Nachrichten.
2. Schlüssel und Sitzung auf dem Gerät.
3. Wer mit wem in welchem Raum ist (Metadaten).
4. Die Echtheit der App selbst (APK und Aktualisierungen).

## Wer angreifen könnte

- A: jemand im selben Netz (WLAN, Mobilfunk).
- B: der Betreiber des Brunnens oder jemand, der den Server übernommen hat.
- C: eine andere App auf demselben Gerät.
- D: jemand, der das Gerät in die Hand bekommt (entsperrt oder gesperrt).
- E: jemand, der Links oder QR-Codes verteilt.
- F: jemand, der eine Abhängigkeit oder den Download-Weg manipuliert.

## Bedrohungen und Stand

| Nr. | Bedrohung | Angreifer | Stand |
|---|---|---|---|
| 1 | Mitlesen auf dem Transportweg | A | Gedeckt: nur HTTPS, Klartext ist allein in der Debug-Fassung erlaubt. Inhalte sind zusätzlich Ende-zu-Ende-verschlüsselt (vodozemac über Trixnity, nichts selbst gebaut). |
| 2 | Server liest Nachrichten | B | Gedeckt für verschlüsselte Räume: Der Server sieht nur Chiffrat. |
| 3 | Server schiebt ein fremdes Gerät in ein Konto und liest ab dann mit | B | **Offen.** Die App prüft Geräte nicht gegenseitig (keine Verifizierung, kein Cross-Signing). Sie vertraut jedem Gerät, das der Server meldet. Wichtigste Lücke. |
| 4 | Server sieht Metadaten: wer, wann, mit wem, Raumnamen | B | Offen und im Matrix-Protokoll angelegt. Hilft nur die Wahl des Hosters oder ein eigener Brunnen. |
| 5 | Unverschlüsselter Raum | B, A | Teilweise: Der Testbrunnen verschlüsselt neue Räume von sich aus. Die App zeigt nicht an, ob ein Raum verschlüsselt ist. **Offen.** |
| 6 | Andere App liest Daten der App | C | Gedeckt: Datenbank verschlüsselt, Schlüssel im Android Keystore, kein Backup (`allowBackup=false`), nur `MainActivity` ist von außen erreichbar. |
| 7 | Andere App oder Webseite lässt die App einem Raum beitreten | C, E | Gedeckt seit 0.3.0: Bei jedem Link von außen fragt die App vorher. Ein Raum aus Widget oder Mitteilung öffnet sich nur, wenn man schon drin ist. |
| 8 | Täuschender Link (Zeichen, die die Anzeige verdrehen) | E | Gedeckt: Steuer- und Formatzeichen werden abgelehnt, angezeigt wird genau der Raum, dem beigetreten wird. |
| 9 | Gesperrtes Gerät zeigt Nachrichten | D | Gedeckt: Mitteilungen zeigen auf dem Sperrbildschirm keinen Text, das Widget gibt es nur auf dem Startbildschirm. |
| 10 | Entsperrtes Gerät in fremder Hand | D | **Offen.** Keine eigene Sperre der App, Texte stehen im Widget, Bildschirmfotos sind möglich. Abhilfe heute: das Gerät am Brunnen abmelden lassen. |
| 11 | Gerät verloren oder verkauft | D | Teilweise: Ohne Entsperren kommt niemand an den Schlüssel. Die Sitzung bleibt am Server gültig, bis jemand sie dort beendet. Die App kann fremde Sitzungen nicht beenden. |
| 12 | Gefälschte oder veränderte APK | F, B | Teilweise: Android nimmt Aktualisierungen nur mit derselben Signatur an, auch die aus der App heraus. Beim allerersten Installieren prüft niemand. Abhilfe: Fingerabdruck des Signierschlüssels auf der Download-Seite nennen. **Offen.** |
| 13 | Signierschlüssel verloren oder gestohlen | F | Offen, organisatorisch: Schlüssel liegt bei einer Person. Sicherung an zweitem Ort nötig. Geht er verloren, müssen alle neu installieren und verlieren ihren lokalen Verlauf. |
| 14 | Manipulierte Abhängigkeit beim Bauen | F | **Offen.** Gradle prüft keine Prüfsummen (`verification-metadata.xml` fehlt). `sqlitenity` ist mit 0.0.8 jung. |
| 15 | Einladungsseite als Einfallstor zum Brunnen (gleiche Adresse wie Element) | E | Gedeckt: keine Eingaben außer dem Teil hinter `#`, strenge Prüfung, eigene Content-Security-Policy, kein Zugriff auf Speicher von Element. |
| 16 | Veraltete App ohne Aktualisierung | alle | Gedeckt seit 0.5.0: Die App sieht auf Wunsch am eigenen Brunnen nach und installiert neue Fassungen, auch automatisch (von Haus aus aus). |
| 17 | Schlüssel weg nach Abmelden oder Neuinstallation | Nutzer selbst | Bekannt, kein Angriff: Ältere Nachrichten sind dann auf dem Gerät nicht mehr lesbar. Es gibt keine Schlüsselsicherung. |

| 18 | Brunnen schiebt über die Aktualisierung fremden Code unter | B, A | Gedeckt: Die Quelle ist nur `https://<eigener Brunnen>/opensprings.apk`. Die App bietet nur dieselbe App in höherer Fassung an, und Android installiert nur, was mit dem Schlüssel der installierten App signiert ist. Der Brunnen allein reicht also nicht, es braucht den Signierschlüssel. Ältere Fassungen lehnt Android ab. |
| 19 | Wer Signierschlüssel **und** Brunnen hat, verteilt Code ohne Nachfrage | F, B | **Offen und gewollt eng:** Mit „Automatisch aktualisieren“ darf Android ab Version 12 ohne Nachfrage installieren, sobald die App sich einmal selbst aktualisiert hat. Das Vertrauen liegt dann ganz beim Halter des Schlüssels. Darum ist der Schalter von Haus aus aus. |
| 20 | Neue Rechte der App | C | Bekannt: `REQUEST_INSTALL_PACKAGES` (Android fragt den Menschen einmal, ob diese App installieren darf), `UPDATE_PACKAGES_WITHOUT_USER_ACTION`, `RECEIVE_BOOT_COMPLETED` (Verbindung nach dem Neustart). Die Empfänger dafür sind von außen nicht erreichbar. Die App lädt höchstens 200 MB und nur vom eigenen Brunnen. |
| 21 | Der Brunnen sieht, wann ein Gerät nach Aktualisierungen fragt | B | Bekannt, gering: Der Brunnen sieht das Gerät ohnehin bei jeder Nachricht. |

## Reihenfolge, falls etwas davon gebaut wird

1. Geräte verifizieren (Nr. 3). Ohne das hängt die Vertraulichkeit am Betreiber.
2. Prüfsummen für Abhängigkeiten und Fingerabdruck auf der Download-Seite (Nr. 12, 14).
3. Anzeige „verschlüsselt“ je Raum (Nr. 5).
4. Sperre der App und Schutz vor Bildschirmfotos als Einstellung (Nr. 10).
