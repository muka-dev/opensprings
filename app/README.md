# OpenSprings, App

Schlanke App für einen OpenSprings-Brunnen (Matrix): anmelden, einem Raum beitreten (Einladung, Link oder QR-Code), lesen, schreiben, Mitteilungen ohne Google, Nachrichten-Widget. Lesen und Schreiben sind Ende-zu-Ende-verschlüsselt.

Stand 2026-12-29, Fassung 0.5.0: Logik, Bildschirme (hell und dunkel) und Widget sind getestet. Fassung 0.4.0 läuft signiert auf einem Gerät. Die Aktualisierung aus der App heraus, das Wiederverbinden nach dem Neustart des Geräts und das gestapelte Widget sind auf keinem Gerät geprüft. Was die App schützt und was nicht: `docs/bedrohungsmodell.md`.

## Aufbau

- `shared/`: gemeinsame Logik (Kotlin Multiplatform), Klasse `Spring` mit `login`, `resume`, `logout`, `rooms`, `join`, `messages`, `send`, `incoming`, dazu `roomFromLink` und `roomLink`.
- `androidApp/`: die Android-Oberfläche (Jetpack Compose), `Ui.kt` mit den Bildschirmen (Anmelden, Räume, Nachrichten, Einladen), `SpringService.kt` für Mitteilungen, `Session.kt` für die eine gemeinsame Sitzung. `DeviceStorage.kt` legt Sitzung, Schlüssel und Verlauf in einer verschlüsselten Datenbank ab.
- Matrix und Verschlüsselung kommen aus [Trixnity](https://gitlab.com/connect2x/trixnity/trixnity) 5.13.0 (Apache-2.0) mit vodozemac. Verschlüsselung wird hier nicht selbst gebaut.

## In Android Studio starten

1. Android Studio öffnen, „Open“ wählen und den Ordner `app` auswählen (nicht das ganze Repo).
2. Warten, bis unten „Gradle sync finished“ steht. Fragt Studio nach fehlenden SDK-Teilen (Plattform 36), mit „Install“ bestätigen.
3. Oben ein Gerät wählen (Emulator oder Handy mit USB-Debugging) und auf den grünen Pfeil drücken.

Ohne Studio, im Ordner `app`. Gradle braucht dafür Java 21. Mit Java 25 bricht der Bau ab, die Meldung nennt dann nur die Versionsnummer (etwa „25.0.4“). Java 21 gibt es als Temurin (`winget install EclipseAdoptium.Temurin.21.JDK`); das JDK von Android Studio unter `C:\Program Files\Android\Android Studio\jbr` geht auch. Sind mehrere Java-Versionen installiert, den Pfad beim Aufruf mitgeben: `-Dorg.gradle.java.home="C:\Pfad\zum\jdk-21"`.

Gradle muss außerdem das Android-SDK finden. Android Studio legt dafür beim ersten Öffnen die Datei `local.properties` an. Ohne Studio von Hand, mit Schrägstrichen nach vorn: `sdk.dir=C:/Users/NAME/AppData/Local/Android/Sdk`. Die Datei wird nicht eingecheckt.

```powershell
.\gradlew.bat :androidApp:assembleDebug
```

Die APK liegt danach in `androidApp\build\outputs\apk\debug\androidApp-debug.apk`.

Im Emulator gegen den lokalen Testbrunnen: als Brunnen `http://10.0.2.2:8008` eintragen. Das geht nur in der Debug-Fassung.

## Aussehen

Schlicht wie ein Teil des Systems: Material 3, hell oder dunkel wie das Gerät. Ab Android 12 kommen die Farben vom System (aus dem Hintergrundbild), davor aus einer eigenen ruhigen Palette. Das Brunnenzeichen bleibt. Ab Android 13 gibt es das App-Symbol auch einfarbig in Systemfarben.

## Signierte Fassung zum Weitergeben

Die Debug-Fassung ist nur zum Ausprobieren. Zum Weitergeben braucht es eine Fassung, die mit einem eigenen Schlüssel signiert ist. Der Schlüssel gehört einer Person, liegt außerhalb des Repos und kommt nie in einen Commit.

Einmalig, in der PowerShell (keytool fragt nach einem Passwort und nach dem Namen):

```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v -keystore "$HOME\opensprings-release.jks" -alias opensprings -keyalg RSA -keysize 4096 -validity 10000
```

Dann im Ordner `app` die Datei `keystore.properties` anlegen (steht in `.gitignore`). Pfad mit Schrägstrichen nach vorn, Passwort wie eben vergeben:

```properties
storeFile=C:/Users/NAME/opensprings-release.jks
storePassword=PASSWORT
keyAlias=opensprings
keyPassword=PASSWORT
```

Bauen:

```powershell
.\gradlew.bat :androidApp:assembleRelease
```

Die APK liegt danach in `androidApp\build\outputs\apk\release\androidApp-release.apk`. Ohne `keystore.properties` entsteht eine unsignierte APK, die sich nicht installieren lässt.

- Schlüsseldatei und Passwort an einem zweiten Ort sichern. Ohne sie gibt es keine Aktualisierung mehr, nur Neuinstallation.
- Wechsel von der Debug-Fassung: Die alte App muss erst deinstalliert werden, die Signaturen passen nicht zusammen. Dabei gehen Anmeldung und Schlüssel verloren. Ältere Nachrichten sind danach auf diesem Gerät nicht mehr lesbar, neue ab der Anmeldung schon.
- Auf den Brunnen kommt die APK als Datei `opensprings.apk` neben die Einladungsseite, erreichbar unter `https://<brunnen>/opensprings.apk`. Die Einladungsseite zeigt den Knopf, sobald die Datei da ist.

## Tests

Test zuerst, dann Code. Die Tests laufen gegen einen lokalen Testbrunnen, nie gegen einen echten Server. Sie brauchen die Konten `anna` und `ben` auf einem Synapse mit dem Namen `localhost`.

Testbrunnen: ein lokales Synapse, zum Beispiel per `pip install matrix-synapse` oder mit dem Docker-Image `matrixdotorg/synapse`, Servername `localhost`, Port 8008, Konten `anna` und `ben` mit `register_new_matrix_user` anlegen. Die Passwörter kommen nur über die Umgebungsvariablen unten in die Tests.

```bash
export OPENSPRINGS_TEST_URL=http://localhost:8008
export OPENSPRINGS_TEST_PW_ANNA='…'
export OPENSPRINGS_TEST_PW_BEN='…'
./gradlew :shared:jvmTest
```

Die Bildschirme laufen ohne Gerät (Robolectric) und landen als Bilder in `androidApp/build/screens`:

```bash
./gradlew :androidApp:testDebugUnitTest
```

Was geprüft wird: Anmelden mit richtigem und falschem Passwort, Einladung sehen, Beitreten mit und ohne Einladung, Neustart ohne Passwort (Altes und Neues bleibt lesbar), Abmelden, verschlüsselte Datenbankdatei, Mitteilung nur für Neues von anderen, Beitritt über Links, und dass beide Seiten Klartext lesen, während der Server nur `m.room.encrypted` speichert.

## Mitteilungen ohne Google

Ein Hintergrunddienst hält die Verbindung zum Brunnen, solange jemand angemeldet ist, und zeigt neue Nachrichten als Mitteilung. Es läuft nichts über Google. Der Preis: eine dauerhafte kleine Mitteilung „Verbunden mit dem Brunnen“ und etwas Akku. Nach einem Neustart des Handys beginnt der Dienst erst, wenn die App einmal geöffnet wurde.

## Beitreten per Link oder QR-Code

- In der Raumliste: Link oder Raumadresse einfügen, oder „QR-Code scannen“.
- Links der Form `matrix:r/…` und `matrix:roomid/…` öffnen die App direkt. Auch `https://matrix.to/#/…` wird verstanden, wenn man ihn einfügt.
- Im Raum zeigt „Einladen“ den Link als QR-Code und teilt ihn über „Link teilen“. Der Link führt auf die Einladungsseite des Brunnens (`https://<brunnen>/einladen#<raum>`). Mit App führt die Seite in den Raum, ohne App bietet sie eine passende an. Der Raum steht hinter dem `#` und erreicht den Server nicht.
- Kommt ein Link von außen (andere App, Webseite, gescannter Code), fragt die App vor dem Beitritt nach.
- Ohne Einladung klappt der Beitritt nur, wenn der Raum offen ist. Offen heißt: für alle mit Konto auf diesem Brunnen.

## Widget

„OpenSprings“ in der Widget-Liste des Startbildschirms. Es zeigt die neuesten Nachrichten untereinander, auch mehrere aus einem Raum. Ein Tipp öffnet den Raum. Größer gezogen zeigt es mehr, bis zu sechs.

- „Ruhe bis morgen“: Bis sieben Uhr früh klingelt nichts. Nachrichten kommen weiter an und stehen im Widget.
- Die Texte im Widget liegen nur im Arbeitsspeicher. Beendet das System die App, ist das Widget leer, bis Neues kommt.
- Wer den Startbildschirm sieht, sieht auch diese Texte.

## Aktualisierung ohne Store

Unter „App“ in der Raumliste: „Nachsehen“ fragt den eigenen Brunnen (`https://<brunnen>/opensprings.apk`), lädt eine neuere Fassung und bietet „Installieren“ an. „Automatisch aktualisieren“ (von Haus aus aus) macht das zweimal am Tag im Hintergrund.

- Eine Versionsdatei braucht es nicht: Die App vergleicht das Änderungsdatum der Datei mit dem eigenen Installationsdatum und liest die Fassung dann aus der geladenen APK.
- Android installiert nur, was mit demselben Schlüssel signiert ist und eine höhere Fassung (`versionCode`) hat. Für jede neue Fassung also `versionCode` in `androidApp/build.gradle.kts` erhöhen.
- Beim ersten Mal fragt Android, ob die App installieren darf, und bestätigt die Installation. Hat die App sich einmal selbst aktualisiert, darf Android ab Version 12 ohne Nachfrage installieren.
- Nach der Aktualisierung und nach einem Neustart des Geräts nimmt die App die Verbindung von selbst wieder auf.

## Lizenzen

Unter „App“, „Lizenzen“ steht die Liste aller Bibliotheken mit ihren Lizenzen. Sie entsteht bei jedem Bau neu aus den Angaben der Bibliotheken (`licenseNotices` in `androidApp/build.gradle.kts`) und liegt als `lizenzen.txt` in der App. Stand 0.5.0: alles Apache-2.0 oder MIT, nichts davon steht der AGPL-3.0 für den eigenen Code entgegen (Einschätzung, keine Rechtsberatung).

## Ablage auf dem Gerät

- Die Datenbank ist verschlüsselt (sqlitenity, Apache-2.0). Ihr Schlüssel sind 32 Zufallsbytes.
- Dieser Schlüssel liegt nur verschlüsselt in den App-Daten, und zwar mit einem Schlüssel aus dem Android Keystore.
- Das Passwort wird nie gespeichert. In der Datenbank liegt das Zugangszeichen des Brunnens.
- „Abmelden“ meldet das Gerät am Brunnen ab und löscht Datenbank und Schlüsseldatei.
- Die Tests prüfen dieselbe Ablage auf dem Rechner. Den Teil mit dem Android Keystore kann nur ein Gerät prüfen.

## Regeln

- Keine Passwörter, Schlüssel oder Signaturdateien im Repo.
- Nichts geht in den Play Store, bevor es ausdrücklich entschieden ist.

## Noch nicht drin

- Schlüsselsicherung, Geräteprüfung, Bilder, Räume anlegen.
- Stummschalten einzelner Räume.
- Tests für Dienst, Keystore und Kamera. Die brauchen ein Gerät.
