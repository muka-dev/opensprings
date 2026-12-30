<a name="top"></a>
<p align="center">
  <img src="docs/img/banner-de.svg" alt="OpenSprings. Deine Leute. Deine Quelle." width="100%">
</p>

<p align="center">
  <a href="README.md"><b>English</b></a> ·
  <a href="#try">Ausprobieren</a> ·
  <a href="docs/erste-schritte.md">Erste Schritte</a> ·
  <a href="docs/brunnen-aufsetzen.md">Brunnen aufsetzen</a> ·
  <a href="docs/sicherheit.md">Sicherheit und Grenzen</a> ·
  <a href="docs/fahrplan.md">Fahrplan</a> ·
  <a href="#people">Menschen</a>
</p>

<p align="center">
  <a href="LICENSE"><img alt="Lizenz: AGPL-3.0" src="https://img.shields.io/badge/Lizenz-AGPL--3.0-12779A?style=flat-square"></a>
  <a href="app/README.md"><img alt="Android-App 0.5.0" src="https://img.shields.io/badge/App-0.5.0-12779A?style=flat-square&logo=android&logoColor=white"></a>
  <a href="docs/fahrplan.md"><img alt="Stand: frühe Testfassung" src="https://img.shields.io/badge/Stand-fr%C3%BChe%20Testfassung-F2994A?style=flat-square"></a>
  <a href="https://github.com/muka-dev/opensprings/commits/main"><img alt="Letzter Commit" src="https://img.shields.io/github/last-commit/muka-dev/opensprings?style=flat-square&color=12779A&label=letzter%20Commit"></a>
  <a href="https://github.com/muka-dev/opensprings/issues"><img alt="Offene Issues" src="https://img.shields.io/github/issues/muka-dev/opensprings?style=flat-square&color=12779A&label=offene%20Issues"></a>
  <a href="https://github.com/muka-dev/opensprings/stargazers"><img alt="Sterne auf GitHub" src="https://img.shields.io/github/stars/muka-dev/opensprings?style=flat-square&color=F2994A&label=Sterne"></a>
</p>

<p align="center">
  <img alt="Feed: keiner" src="https://img.shields.io/badge/Feed-keiner-0B2F45?style=flat-square">
  <img alt="Werbung: keine" src="https://img.shields.io/badge/Werbung-keine-0B2F45?style=flat-square">
  <img alt="Algorithmus: keiner" src="https://img.shields.io/badge/Algorithmus-keiner-0B2F45?style=flat-square">
  <img alt="Google-Dienste: keine" src="https://img.shields.io/badge/Google--Dienste-keine-0B2F45?style=flat-square">
  <img alt="Follower-Zahl: zählen wir nicht" src="https://img.shields.io/badge/Follower--Zahl-z%C3%A4hlen%20wir%20nicht-0B2F45?style=flat-square">
  <a href="docs/sicherheit.md"><img alt="Unabhängige Prüfung: noch nicht" src="https://img.shields.io/badge/unabh%C3%A4ngige%20Pr%C3%BCfung-noch%20nicht-D9742B?style=flat-square"></a>
</p>

<h1 align="center">Ein kleiner Raum zum Reden,<br>der dir und deinen Leuten gehört</h1>

<p align="center">
  Dein Profil auf den großen Plattformen bleibt deine Bühne.<br>
  Der Brunnen ist der Raum dahinter: ohne Feed, ohne Werbung, ohne Rangfolge. Drin ist, wen du eingeladen hast.
</p>

<p align="center">
  <img src="docs/img/buehne-und-brunnen.svg" alt="Links: eine Bühne mit einer Person, die sendet, und einer großen Menge. Rechts: ein kleiner Kreis von Menschen um einen Brunnen, alle miteinander verbunden." width="92%">
</p>

<table align="center">
  <tr>
    <td width="50%" valign="top" align="center"><b>Die Bühne</b><br>Eine Person sendet, Tausende schauen zu.<br>Jemand anderes entscheidet, wer was sieht.</td>
    <td width="50%" valign="top" align="center"><b>Der Brunnen</b><br>8 bis 150 Menschen, und alle reden.<br>Er läuft auf einem Server, den du dir ausgesucht hast.</td>
  </tr>
</table>

<p align="center"><b>Behalt die Bühne. Nimm den Brunnen dazu.</b></p>

In diesem Repository liegen zwei Dinge: **eine schlanke Android-App** und **das Rezept für den Server dahinter**. Wir nennen ihn Brunnen, nach dem Dorfbrunnen, an dem man sich traf, lange bevor es Feeds gab. Technisch ist das ein gewöhnlicher [Matrix](https://matrix.org)-Server mit vorsichtigen Voreinstellungen.

OpenSprings ist freie Software. Und es ist jung, das sagen wir dazu: Lies [Was noch nicht geht](#limits), bevor du dich darauf verlässt.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/img/app-dunkel.png">
    <img src="docs/img/app-hell.png" alt="Bildschirme der App: Anmelden, Raumliste, ein Gespräch, Einladen per QR-Code" width="100%">
  </picture>
</p>

## <img src="docs/img/icons/drop.svg" width="28" align="top" alt=""> Wozu

Wer eine Gemeinschaft auf einer fremden Plattform pflegt, kennt das. Die Reichweite sinkt, und niemand sagt, warum. Ein Konto ist am Freitagabend gesperrt. Die Liste der eigenen Leute lässt sich nicht mitnehmen.

Ein Brunnen repariert die Plattform nicht, und er verlangt auch nicht, dass du sie verlässt. Er kommt dazu. Ein ruhiger Ort, an dem

- deine Leute erreichbar bleiben, auch wenn ein Algorithmus gerade woanders hinschaut,
- alle reden können und nicht nur die Person mit dem Profil,
- die Gespräche auf einem Server liegen, den du dir ausgesucht hast, mit Software, die jeder Zeile für Zeile nachlesen kann.

Wir versprechen keine Reichweite und kein Einkommen. Ein Brunnen ist kleiner als ein Profil, und genau so ist er gemeint. Wird ein Raum größer als 150 Menschen, macht man einen zweiten auf.

Wer keinen Brunnen will, hat nichts falsch gemacht.

<details>
<summary><b>Bühne oder Brunnen? Der ehrliche Vergleich</b></summary>
<br>

| | Die Bühne (große Plattform) | Der Brunnen |
|---|---|---|
| Reichweite | Riesig | Keine. Mit Absicht |
| Wer entscheidet, was man sieht | Ein Algorithmus | Niemand. Die neueste Nachricht steht unten |
| Werbung | Ja | Nein |
| Menschen im Raum | Tausende | 8 bis 150 |
| Wer redet | Vor allem du | Alle |
| Wo es liegt | Auf deren Servern | Auf einem Server deiner Wahl |
| Was es kostet | Deine Aufmerksamkeit | Jemand muss einen kleinen Server betreiben |
| Wie rund es läuft | Viele Jahre Feinschliff | Fassung 0.5. Wir arbeiten daran |
| Unser Rat | Behalten | Dazunehmen |

</details>

## <img src="docs/img/icons/check.svg" width="28" align="top" alt=""> Was heute geht

Fassung 0.5.0, Dezember 2026. Fassung 0.4.0 läuft auf einem echten Handy. Was 0.5.0 dazubringt (Aktualisierung aus der App heraus, gestapeltes Widget, Wiederverbinden nach dem Neustart), hat die Tests bestanden, ist aber noch auf keinem Gerät geprüft.

<table>
  <tr>
    <td width="50%" valign="top"><img src="docs/img/icons/key.svg" width="40" alt=""><br><b>Anmelden</b><br>An jedem Brunnen, mit Name und Passwort.</td>
    <td width="50%" valign="top"><img src="docs/img/icons/qr.svg" width="40" alt=""><br><b>Beitreten per Link oder QR-Code</b><br>Kommt ein Link von außen, fragt die App vorher nach.</td>
  </tr>
  <tr>
    <td valign="top"><img src="docs/img/icons/lock.svg" width="40" alt=""><br><b>Lesen und schreiben, verschlüsselt</b><br>Ende zu Ende, nur Text. Auf dem Server liegt nur Chiffrat.</td>
    <td valign="top"><img src="docs/img/icons/bell.svg" width="40" alt=""><br><b>Mitteilungen ohne Google</b><br>Die App hält ihre eigene Verbindung. Kein Firebase, keine Play-Dienste.</td>
  </tr>
  <tr>
    <td valign="top"><img src="docs/img/icons/widget.svg" width="40" alt=""><br><b>Widget für den Startbildschirm</b><br>Die neuesten Nachrichten, dazu der Schalter „Ruhe bis morgen“.</td>
    <td valign="top"><img src="docs/img/icons/update.svg" width="40" alt=""><br><b>Aktualisierung ohne Store</b><br>Wer es einschaltet, lässt die App am eigenen Brunnen nach einer neueren Fassung sehen. Von Haus aus ist das aus.</td>
  </tr>
  <tr>
    <td valign="top"><img src="docs/img/icons/looks.svg" width="40" alt=""><br><b>Sieht aus wie ein Teil des Handys</b><br>Material 3, hell und dunkel, ab Android 12 in den Farben des Systems.</td>
    <td valign="top"><img src="docs/img/icons/device.svg" width="40" alt=""><br><b>Sorgfältig auf dem Gerät</b><br>Verschlüsselte Datenbank, Schlüssel im Android Keystore, das Passwort wird nie gespeichert.</td>
  </tr>
  <tr>
    <td valign="top" colspan="2"><img src="docs/img/icons/server.svg" width="40" alt=""><br><b>Ein Testbrunnen läuft</b><br>Synapse und Element hinter Caddy. Selbstanmeldung ist aus, Konten legt der Betreiber an, und mit anderen Matrix-Servern redet er nicht.</td>
  </tr>
</table>

<p align="center">
  <img src="docs/img/widget.png" alt="Das Widget mit zwei neuen Nachrichten und dem Schalter Ruhe bis morgen" width="340">
</p>

### Vom QR-Code zur ersten Nachricht

```mermaid
flowchart LR
    A(["Jemand schickt dir<br/>einen Link oder QR-Code"]) --> B["Einladungsseite<br/>des Brunnens"]
    B -->|Android| C["OpenSprings-App"]
    B -->|"alles andere"| D["Browser,<br/>nichts zu installieren"]
    C --> E{"Die App fragt:<br/>diesem Raum beitreten?"}
    E -->|ja| F(["Du bist drin.<br/>Sag hallo."])
    D --> F
```

<a name="limits"></a>

## <img src="docs/img/icons/cone.svg" width="28" align="top" alt=""> Was noch nicht geht

Das sollst du von uns hören und nicht erst später merken.

| Wie wichtig | Was fehlt | Was das für dich heißt |
|---|---|---|
| **Ernst** | **Die App prüft Geräte nicht** | Nachrichten sind Ende-zu-Ende-verschlüsselt, aber die App vertraut jedem Gerät, das der Server meldet. Wer den Brunnen betreibt oder seinen Server übernimmt, könnte einem Konto ein Gerät unterschieben und ab dann mitlesen. Solange die Geräteprüfung fehlt, hängt die Vertraulichkeit am Vertrauen in den Betreiber. |
| Gut zu wissen | **Der Betreiber sieht Metadaten** | Wer in welchem Raum ist, wann geschrieben wird, wie die Räume heißen. So ist Matrix gebaut. |
| Gut zu wissen | **Keine Schlüsselsicherung** | Nach Abmelden oder Neuinstallation sind ältere Nachrichten auf diesem Gerät nicht mehr lesbar. |
| Gut zu wissen | **Nicht unabhängig geprüft** | Das Bedrohungsmodell haben die geschrieben, die auch den Code geschrieben haben. |
| Fehlt noch | **Keine Bilder, kein Anlegen von Räumen in der App, kein iOS** | Räume legt man vorerst in der Weboberfläche an. |
| Fehlt noch | **In keinem App-Laden** | Man baut die App selbst oder bekommt eine signierte Datei vom Betreiber des eigenen Brunnens. |
| Neu | **Server-Paket in [`brunnen/`](brunnen/README.md)** | Eine Datei ausfüllen, ein Befehl. Auf einem echten Server noch nicht geprüft. |
| Fehlt noch | **Oberfläche nur auf Deutsch** | Englisch steht als Erstes auf der Liste. |

„OpenSprings“ ist ein Arbeitsname, die Markenprüfung steht noch aus ([Name und Logo](MARKE.md)). Alles im Einzelnen: [Sicherheit und Grenzen](docs/sicherheit.md).

### Wer was lesen kann

```mermaid
sequenceDiagram
    autonumber
    participant A as Annas Handy
    participant S as Der Brunnen (Server)
    participant B as Bens Handy
    A->>S: Welche Geräte sind in diesem Raum?
    S-->>A: Bens Handy
    Note over A: verschlüsselt „Bis Mittwoch“<br/>für genau diese Geräte
    A->>S: Chiffrat
    Note over S: speichert Chiffrat,<br/>kann es nicht lesen
    S->>B: Chiffrat
    Note over B: entschlüsselt und zeigt<br/>„Bis Mittwoch“
    Note over A,S: Die Lücke heute: Schritt 2 wird nicht nachgeprüft.<br/>Die App glaubt dem Server die Geräteliste.
```

<a name="try"></a>

## <img src="docs/img/icons/play.svg" width="28" align="top" alt=""> Ausprobieren

<details open>
<summary><b>Du hast eine Einladung bekommen</b></summary>
<br>

Link öffnen oder Code scannen. Die Einladungsseite führt in den Raum: auf Android mit der App, wenn der Betreiber deines Brunnens sie anbietet, sonst ohne Installation im Browser. Schritt für Schritt: [Erste Schritte](docs/erste-schritte.md).

</details>

<details>
<summary><b>Du willst die App bauen</b></summary>
<br>

Dafür brauchst du Android Studio oder ein JDK 21 mit dem Android-SDK (Plattform 36).

```bash
git clone https://github.com/muka-dev/opensprings.git
cd opensprings/app
./gradlew :androidApp:assembleDebug
```

Die Datei liegt danach in `androidApp/build/outputs/apk/debug/`. Signieren, Tests und der Aufbau des Codes stehen in [`app/README.md`](app/README.md).

</details>

<details>
<summary><b>Du willst einen Brunnen betreiben</b></summary>
<br>

Nimm das Paket in [`brunnen/`](brunnen/README.md): Repository holen, Adresse und Namen eintragen, `docker compose up -d`. Du brauchst einen Server mit Docker und eine eigene Adresse. Ein Hosting, das man einfach bucht, gibt es noch nicht.

</details>

## <img src="docs/img/icons/parts.svg" width="28" align="top" alt=""> Wie es zusammenhängt

```mermaid
flowchart LR
    A["OpenSprings-App<br/>(Android)"] -- "HTTPS, Inhalt verschlüsselt" --> C
    B["Weboberfläche<br/>(Element)"] -- "HTTPS, Inhalt verschlüsselt" --> C
    C["Caddy<br/>Zertifikat, gesperrte Pfade"] --> D["Synapse<br/>Matrix-Server"]
    D --> E[("Nachrichten,<br/>verschlüsselt abgelegt")]
    C --> F["Einladungsseite<br/>Link und QR-Code"]
```

Wir haben kein Protokoll erfunden und keine Verschlüsselung selbst gebaut. OpenSprings ist die kleine App, die Voreinstellungen und die Erklärung drumherum. Weil ein Brunnen ein gewöhnlicher Matrix-Server ist, bist du nicht an unsere App gebunden: Jede Matrix-App kann mit ihm reden.

<p align="center">
  <img alt="Kotlin Multiplatform" src="https://img.shields.io/badge/Kotlin%20Multiplatform-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">
  <img alt="Material 3" src="https://img.shields.io/badge/Material%203-757575?style=for-the-badge&logo=materialdesign&logoColor=white">
  <img alt="Matrix" src="https://img.shields.io/badge/Matrix-000000?style=for-the-badge&logo=matrix&logoColor=white">
  <img alt="Docker" src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white">
  <img alt="Caddy" src="https://img.shields.io/badge/Caddy-1F88C0?style=for-the-badge&logo=caddy&logoColor=white">
</p>

## <img src="docs/img/icons/map.svg" width="28" align="top" alt=""> Wohin es geht

```mermaid
timeline
    title Fahrplan, mit Absicht ohne Termine
    section Fertig
        0.1 bis 0.4 : Anmelden, beitreten, lesen, schreiben : Mitteilungen ohne Google : Widget, Einladung per QR-Code
        0.5 : Aktualisierung aus der App : Gestapeltes Widget : Lizenzen in der App
        Brunnen : Server-Paket, ein Ordner, ein Befehl : Sichern und Zurückspielen als Skript
    section Als Nächstes
        Vertrauen : Geräte prüfen : Anzeigen, ob ein Raum verschlüsselt ist : Prüfsummen für Abhängigkeiten
        App : Schlüsselsicherung : Räume anlegen, Bilder schicken : Englische Oberfläche
    section Später
        Offene Fragen : iOS : Brunnen, die miteinander reden : Unabhängige Prüfung
```

Ohne Termine: Das Projekt tragen sehr wenige Menschen, und ein Datum, das wir nicht halten, hilft niemandem. Die ganze Liste steht im [Fahrplan](docs/fahrplan.md).

<a name="people"></a>

## <img src="docs/img/icons/people.svg" width="28" align="top" alt=""> Menschen

### Wer hier baut

<p>
  <a href="https://github.com/muka-dev/opensprings/graphs/contributors"><img src="https://contrib.rocks/image?repo=muka-dev/opensprings" alt="Alle, die in dieses Repository etwas beigetragen haben"></a>
</p>

Dieses Bild füllt sich von selbst. Wer was macht:

| Wer | Was |
|---|---|
| [muka-dev](https://github.com/muka-dev) | Die Idee und die Richtung. Probiert jede Fassung auf einem echten Handy aus, hält den Signierschlüssel, betreibt den Testbrunnen und entscheidet, was hineinkommt. |
| Claude, ein KI-Modell von Anthropic | Hat den größten Teil des Codes, der Tests und dieser Seiten geschrieben, angeleitet und geprüft von einem Menschen. Das sagen wir lieber, als dich raten zu lassen. |
| **Du?** | Die nächste Zeile ist frei. |

### Auf wessen Schultern wir stehen

OpenSprings ist eine dünne Schicht. Die schwere Arbeit haben Menschen gemacht, die noch nie von uns gehört haben:

| Projekt | Was wir davon haben |
|---|---|
| [Matrix](https://matrix.org) | Das offene Protokoll, das hier alles spricht |
| [Trixnity](https://gitlab.com/connect2x/trixnity/trixnity) und vodozemac | Matrix in Kotlin und die Verschlüsselung |
| [Synapse](https://github.com/element-hq/synapse) | Der Server |
| [Element](https://github.com/element-hq/element-web) | Die Weboberfläche |
| [Caddy](https://caddyserver.com) | Zertifikate, die sich selbst erneuern, und eine Tür, die zu bleibt |
| [ZXing](https://github.com/zxing/zxing) | QR-Codes |

Danke. Wenn dir OpenSprings gefällt, gib zuerst ihnen einen Stern.

### Vier Wege zu helfen, drei davon ohne Code

<table>
  <tr>
    <td width="25%" valign="top" align="center"><img src="docs/img/icons/chat.svg" width="40" alt=""><br><b>Ausprobieren und erzählen</b><br>„Ich habe X erwartet und Y bekommen“ ist Gold wert.</td>
    <td width="25%" valign="top" align="center"><img src="docs/img/icons/book.svg" width="40" alt=""><br><b>Unsere Texte verbessern</b><br>Wenn du etwas zweimal lesen musstest, ist das unser Fehler.</td>
    <td width="25%" valign="top" align="center"><img src="docs/img/icons/server.svg" width="40" alt=""><br><b>Einen Brunnen betreiben</b><br>Und aufschreiben, was in der Anleitung gefehlt hat.</td>
    <td width="25%" valign="top" align="center"><img src="docs/img/icons/key.svg" width="40" alt=""><br><b>Code schicken</b><br>Erst der Test. Keine selbstgebaute Kryptografie.</td>
  </tr>
</table>

Wie genau: [Mitmachen](docs/mitmachen.md). Eine Sicherheitslücke gefunden? Bitte nicht mit Einzelheiten in ein öffentliches Issue; der Weg steht in [Sicherheit und Grenzen](docs/sicherheit.md).

## <img src="docs/img/icons/chat.svg" width="28" align="top" alt=""> Was Leute fragen

<details>
<summary><b>Ist das das nächste Instagram?</b></summary>
<br>
Nein. Es ist der Raum hinter deinem Profil. Hier geht niemand viral, und genau das ist die Funktion.
</details>

<details>
<summary><b>Können meine 50.000 Follower rein?</b></summary>
<br>
Bitte nicht. Ein Raum ist für 8 bis 150 Menschen gedacht, die wirklich miteinander reden. Wie viele Leser ein kleiner Server verträgt, ist noch nicht gemessen, darum raten wir keine Zahl.
</details>

<details>
<summary><b>Ist das sicher?</b></summary>
<br>
Nachrichten sind Ende-zu-Ende-verschlüsselt, mit Kryptografie, die wir nicht selbst geschrieben haben. Aber die App prüft Geräte noch nicht. Heute musst du also der Person vertrauen, die deinen Brunnen betreibt. Für Gespräche, bei denen das nicht geht, ist diese Fassung das falsche Werkzeug. Die lange Antwort: <a href="docs/sicherheit.md">Sicherheit und Grenzen</a>.
</details>

<details>
<summary><b>Warum gibt es die App nicht im Play Store?</b></summary>
<br>
Vorerst mit Absicht. Du bekommst eine signierte Datei vom Betreiber deines Brunnens oder baust sie selbst.
</details>

<details>
<summary><b>Muss ich eure App nehmen?</b></summary>
<br>
Nein. Ein Brunnen ist ein gewöhnlicher Matrix-Server. Element und andere Matrix-Apps gehen auch.
</details>

<details>
<summary><b>Hat das wirklich eine KI geschrieben?</b></summary>
<br>
Das meiste, ja: Code, Tests und diese Seite. Ein Mensch entscheidet, was gebaut wird, und prüft das Ergebnis auf einem echten Handy. Genau deshalb ist die Liste der Grenzen oben so lang. Wir haben alles aufgeschrieben, von dem wir wissen, dass es fehlt.
</details>

<details>
<summary><b>Warum „Spring“ und warum „Brunnen“?</b></summary>
<br>
Spring heißt Quelle, Frühling und Sprung. Der Brunnen ist der Dorfbrunnen: der Ort, an dem man sich traf und redete, lange bevor jemand den Feed erfand.
</details>

## <img src="docs/img/icons/book.svg" width="28" align="top" alt=""> Dokumentation

| | |
|---|---|
| [Erste Schritte](docs/erste-schritte.md) | Du hast eine Einladung. Und jetzt? |
| [Brunnen aufsetzen](docs/brunnen-aufsetzen.md) | Der Server: was man braucht, wie der Testbrunnen eingerichtet ist |
| [Sicherheit und Grenzen](docs/sicherheit.md) | Was geschützt ist und was nicht, ohne Fachwörter |
| [Fahrplan](docs/fahrplan.md) | Was als Nächstes kommt und in welcher Reihenfolge |
| [Mitmachen](docs/mitmachen.md) | Fehler melden, Änderungen schicken |
| [Die App](app/README.md) | Bauen, signieren, Tests, Aufbau des Codes |

## <img src="docs/img/icons/scale.svg" width="28" align="top" alt=""> Lizenz

[AGPL-3.0](LICENSE). Du darfst die Software nutzen, lesen, ändern und weitergeben. Wer eine geänderte Fassung als Dienst für andere betreibt, gibt seine Änderungen unter derselben Lizenz weiter.

Trixnity, sqlitenity und ZXing stehen unter Apache-2.0. Synapse, Element, Caddy und Matrix sind Projekte und Namen ihrer jeweiligen Inhaber; OpenSprings ist mit ihnen nicht verbunden.

<p align="center">
  <br>
  <img src="docs/img/logo.svg" width="56" alt="">
  <br>
  <sub>Gebaut von einem Menschen und einer KI. Beschwerden an beide.</sub>
  <br>
  <a href="#top"><sub>Nach oben</sub></a>
</p>
