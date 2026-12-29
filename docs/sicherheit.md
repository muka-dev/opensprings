# Sicherheit und Grenzen

Kurz gesagt: OpenSprings verschlüsselt, was du schreibst, auf dem Weg und auf dem Server. Es schützt dich heute **noch nicht** vor einem Betreiber, der es darauf anlegt. Wer einen Brunnen nutzt, vertraut im Moment der Person, die ihn betreibt.

Diese Seite erklärt das ohne Fachwörter. Die vollständige Tabelle steht im [Bedrohungsmodell](../app/docs/bedrohungsmodell.md).

Stand: Fassung 0.5.0, Dezember 2026. Geschrieben von denen, die auch den Code geschrieben haben. Eine unabhängige Prüfung gab es nicht.

## Was geschützt ist

| Wovor | Wie |
|---|---|
| Jemand im selben WLAN liest mit | Die App spricht nur über HTTPS. Der Inhalt ist zusätzlich Ende-zu-Ende-verschlüsselt. |
| Der Server liest die Nachrichten | In verschlüsselten Räumen liegt auf dem Server nur Chiffrat. Der Testbrunnen verschlüsselt neue Räume von sich aus. |
| Eine andere App auf dem Handy greift zu | Die Datenbank ist verschlüsselt, ihr Schlüssel liegt im Android Keystore. Die App nimmt nicht an Android-Backups teil. |
| Ein Link lässt dich unbemerkt einem Raum beitreten | Bei jedem Link von außen fragt die App vorher und zeigt genau den Raum, um den es geht. |
| Das gesperrte Handy zeigt Nachrichten | Mitteilungen zeigen auf dem Sperrbildschirm keinen Text. |
| Dein Passwort liegt auf dem Gerät | Es wird nie gespeichert. Gespeichert wird ein Zugangszeichen, das der Brunnen widerrufen kann. |

Die Verschlüsselung ist nicht von uns. Sie kommt aus vodozemac, eingebunden über Trixnity. Selbstgebaute Kryptografie gibt es in diesem Projekt nicht.

## Was nicht geschützt ist

### Der Betreiber könnte ein Gerät unterschieben

Das ist die wichtigste Lücke. Matrix verschlüsselt jede Nachricht für alle Geräte der Menschen im Raum. Welche Geräte das sind, sagt der Server. Andere Matrix-Apps lassen dich Geräte gegenseitig bestätigen und warnen, wenn ein unbestätigtes auftaucht. **OpenSprings kann das noch nicht.** Die App vertraut jedem Gerät, das der Server meldet.

Wer den Brunnen betreibt oder seinen Server übernommen hat, könnte also einem Konto ein weiteres Gerät hinzufügen und ab diesem Moment mitlesen. Ältere Nachrichten bekäme dieses Gerät nicht.

Was das heute heißt: Nimm einen Brunnen, dessen Betreiber du kennst. Für Gespräche, bei denen du dem Betreiber nicht trauen kannst oder darfst, ist OpenSprings in dieser Fassung nicht das richtige Werkzeug.

### Der Betreiber sieht, wer mit wem

Wer in welchem Raum ist, wann geschrieben wird und wie die Räume heißen, sieht der Server. Das liegt am Protokoll und nicht an uns. Dagegen hilft nur die Wahl des Betreibers oder ein eigener Brunnen.

### Das entsperrte Handy in fremder Hand

Die App hat keine eigene Sperre. Wer dein entsperrtes Handy hält, liest mit, auch im Widget, und kann Bildschirmfotos machen.

### Die App zeigt nicht an, ob ein Raum verschlüsselt ist

Auf dem Testbrunnen sind neue Räume verschlüsselt. Auf einem anderen Brunnen muss das nicht so sein, und die App sagt es dir bisher nicht.

### Die erste Installation prüft niemand

Android nimmt Aktualisierungen nur an, wenn sie mit demselben Schlüssel signiert sind. Bei der allerersten Installation gibt es diesen Vergleich nicht. Ein veröffentlichter Fingerabdruck des Schlüssels fehlt noch.

### Automatische Aktualisierung heißt Vertrauen in zwei Dinge

Die App kann neue Fassungen vom eigenen Brunnen holen. Wer das auf „automatisch“ stellt, erlaubt Android ab Version 12, sie ohne Nachfrage zu installieren. Wer den Signierschlüssel **und** den Brunnen in der Hand hat, könnte so Code verteilen. Darum ist der Schalter von Haus aus aus.

### Keine Schlüsselsicherung

Nach Abmelden oder Neuinstallation sind ältere Nachrichten auf dem Gerät nicht mehr lesbar.

### Beim Bauen werden Abhängigkeiten nicht gegen Prüfsummen geprüft

Eine manipulierte Bibliothek würde der Bau heute nicht bemerken.

## In welcher Reihenfolge wir das angehen

1. Geräte gegenseitig prüfen.
2. Prüfsummen für Abhängigkeiten, Fingerabdruck des Signierschlüssels auf der Download-Seite.
3. Anzeige „verschlüsselt“ je Raum.
4. Sperre der App und Schutz vor Bildschirmfotos als Einstellung.

Der Stand dazu steht im [Fahrplan](fahrplan.md).

## Eine Lücke melden

Bitte keine Einzelheiten in ein öffentliches Issue schreiben. Lege ein Issue an, in dem nur steht, dass du eine Sicherheitslücke melden willst, und wir vereinbaren einen vertraulichen Weg. Wir antworten, so schnell wir können. Das Projekt wird von sehr wenigen Menschen getragen, eine feste Frist können wir nicht zusagen.

Diese Seite ist keine Rechtsauskunft und keine Aussage darüber, ob OpenSprings für einen bestimmten Zweck rechtlich genügt.
