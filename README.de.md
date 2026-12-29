<p align="center">
  <img src="docs/img/banner.svg" alt="OpenSprings. Your people. Your spring." width="100%">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="docs/erste-schritte.md">Erste Schritte</a> ·
  <a href="docs/brunnen-aufsetzen.md">Brunnen aufsetzen</a> ·
  <a href="docs/sicherheit.md">Sicherheit und Grenzen</a> ·
  <a href="docs/fahrplan.md">Fahrplan</a> ·
  <a href="docs/mitmachen.md">Mitmachen</a>
</p>

# OpenSprings

**Deine Leute. Deine Quelle.**

Ein kleiner Raum zum Reden, der dir und deinen Leuten gehört. Dein Profil auf den großen Plattformen bleibt deine Bühne. Der Brunnen ist der Raum dahinter: ohne Feed, ohne Werbung, ohne Rangfolge. Drin ist, wen du eingeladen hast.

In diesem Repository liegen zwei Dinge:

- **eine schlanke Android-App**, mit der man in so einem Raum liest und schreibt, und
- **das Rezept für den Server dahinter**. Wir nennen ihn Brunnen. Technisch ist das ein gewöhnlicher [Matrix](https://matrix.org)-Server mit vorsichtigen Voreinstellungen.

OpenSprings ist freie Software unter der AGPL-3.0. Und es ist jung. Lies bitte [Was heute geht](#was-heute-geht), bevor du dich darauf verlässt.

<p align="center">
  <img src="docs/img/app-hell.png" alt="Vier Bildschirme der App: Anmelden, Raumliste, ein Gespräch, Einladen per QR-Code" width="100%">
</p>

## Wozu

Wer eine Gemeinschaft auf einer fremden Plattform pflegt, kennt das. Die Reichweite sinkt, und niemand sagt, warum. Ein Konto ist am Freitagabend gesperrt. Die Liste der eigenen Leute lässt sich nicht mitnehmen.

Ein Brunnen repariert die Plattform nicht, und er verlangt auch nicht, dass du sie verlässt. Er kommt dazu. Ein ruhiger Ort, an dem

- deine Leute erreichbar bleiben, auch wenn ein Algorithmus gerade woanders hinschaut,
- alle reden können und nicht nur die Person mit dem Profil,
- die Gespräche auf einem Server liegen, den du dir ausgesucht hast, mit Software, die jeder Zeile für Zeile nachlesen kann.

Wir versprechen keine Reichweite und kein Einkommen. Ein Brunnen ist kleiner als ein Profil, und genau so ist er gemeint. Wir denken an 8 bis 150 Menschen je Raum. Wird es mehr, macht man einen zweiten auf.

Wer keinen Brunnen will, hat nichts falsch gemacht.

## Was heute geht

Fassung 0.5.0, Dezember 2026. Fassung 0.4.0 läuft auf einem echten Handy. Was 0.5.0 dazubringt (Aktualisierung aus der App heraus, gestapeltes Widget, Wiederverbinden nach dem Neustart), hat die Tests bestanden, ist aber noch auf keinem Gerät geprüft.

| | |
|---|---|
| **Anmelden** | an jedem Brunnen, mit Name und Passwort |
| **Einem Raum beitreten** | per Einladung, Link oder QR-Code. Kommt ein Link von außen, fragt die App vorher nach |
| **Lesen und schreiben** | Ende-zu-Ende-verschlüsselt, nur Text |
| **Mitteilungen ohne Google** | die App hält ihre eigene Verbindung, kein Firebase, keine Play-Dienste |
| **Widget** | die neuesten Nachrichten auf dem Startbildschirm, dazu der Schalter „Ruhe bis morgen“ |
| **Aktualisierung ohne Store** | wer es einschaltet, lässt die App am eigenen Brunnen nach einer neueren Fassung sehen und sie installieren. Von Haus aus ist das aus |
| **Aussehen** | Material 3, hell und dunkel, ab Android 12 in den Farben des Systems |
| **Auf dem Gerät** | verschlüsselte Datenbank, Schlüssel im Android Keystore, das Passwort wird nie gespeichert |
| **Server** | ein Testbrunnen läuft: Synapse und Element hinter Caddy, keine Selbstanmeldung, kein Verbund mit anderen Servern |

<p align="center">
  <img src="docs/img/app-dunkel.png" alt="Dieselben Bildschirme im dunklen Modus" width="78%">
</p>

## Was noch nicht geht

Das sollst du von uns hören und nicht erst später merken.

- **Die App prüft Geräte nicht.** Nachrichten sind Ende-zu-Ende-verschlüsselt, aber die App vertraut jedem Gerät, das der Server meldet. Wer den Brunnen betreibt oder seinen Server übernimmt, könnte einem Konto ein Gerät unterschieben und ab dann mitlesen. Solange die Geräteprüfung fehlt, hängt die Vertraulichkeit am Vertrauen in den Betreiber. Mehr dazu in [Sicherheit und Grenzen](docs/sicherheit.md).
- **Der Betreiber sieht Metadaten**: wer in welchem Raum ist, wann geschrieben wird, wie die Räume heißen. So ist Matrix gebaut.
- **Keine Schlüsselsicherung.** Nach Abmelden oder Neuinstallation sind ältere Nachrichten auf diesem Gerät nicht mehr lesbar.
- **Keine Bilder, kein Anlegen von Räumen in der App, kein iOS.** Räume legt man vorerst in der Weboberfläche an.
- **In keinem App-Laden.** Man baut die App selbst oder bekommt eine signierte Datei vom Betreiber des eigenen Brunnens.
- **Nicht unabhängig geprüft.** Das Bedrohungsmodell haben die geschrieben, die auch den Code geschrieben haben.
- **Noch kein Server-Paket in diesem Repository**, das mit einem Befehl startet. Die Anleitung beschreibt den laufenden Testbrunnen. Das Paket folgt.

Die Oberfläche ist vorerst deutsch. „OpenSprings“ ist ein Arbeitsname, die Markenprüfung steht noch aus.

## Ausprobieren

**Du hast eine Einladung bekommen.** Link öffnen oder Code scannen. Die Einladungsseite führt in den Raum: auf Android mit der App, wenn der Betreiber deines Brunnens sie anbietet, sonst ohne Installation im Browser. Schritt für Schritt: [Erste Schritte](docs/erste-schritte.md).

**Du willst die App bauen.** Dafür brauchst du Android Studio oder ein JDK 21 mit dem Android-SDK (Plattform 36).

```bash
git clone https://github.com/muka-dev/opensprings.git
cd opensprings/app
./gradlew :androidApp:assembleDebug
```

Die Datei liegt danach in `androidApp/build/outputs/apk/debug/`. Signieren, Tests und der Aufbau des Codes stehen in [`app/README.md`](app/README.md).

**Du willst einen Brunnen betreiben.** Lies [Brunnen aufsetzen](docs/brunnen-aufsetzen.md). Heute heißt das: Docker, eine eigene Adresse und ein bis zwei Stunden an der Kommandozeile.

## Wie es zusammenhängt

```mermaid
flowchart LR
    A["OpenSprings-App<br/>(Android)"] -- "HTTPS, Inhalt verschlüsselt" --> C
    B["Weboberfläche<br/>(Element)"] -- "HTTPS, Inhalt verschlüsselt" --> C
    C["Caddy<br/>Zertifikat, gesperrte Pfade"] --> D["Synapse<br/>Matrix-Server"]
    D --> E[("Nachrichten,<br/>verschlüsselt abgelegt")]
    C --> F["Einladungsseite<br/>Link und QR-Code"]
```

Wir haben kein Protokoll erfunden und keine Verschlüsselung selbst gebaut. Matrix und die Verschlüsselung kommen aus [Trixnity](https://gitlab.com/connect2x/trixnity/trixnity) mit vodozemac. Der Server ist [Synapse](https://github.com/element-hq/synapse), die Weboberfläche [Element](https://github.com/element-hq/element-web), die Tür [Caddy](https://caddyserver.com). OpenSprings ist die kleine App, die Voreinstellungen und die Erklärung drumherum.

Weil ein Brunnen ein gewöhnlicher Matrix-Server ist, bist du nicht an unsere App gebunden. Jede Matrix-App kann mit ihm reden.

## Dokumentation

| | |
|---|---|
| [Erste Schritte](docs/erste-schritte.md) | Du hast eine Einladung. Und jetzt? |
| [Brunnen aufsetzen](docs/brunnen-aufsetzen.md) | Der Server: was man braucht, wie der Testbrunnen eingerichtet ist |
| [Sicherheit und Grenzen](docs/sicherheit.md) | Was geschützt ist und was nicht, ohne Fachwörter |
| [Fahrplan](docs/fahrplan.md) | Was als Nächstes kommt und in welcher Reihenfolge |
| [Mitmachen](docs/mitmachen.md) | Fehler melden, Änderungen schicken, Hausregeln |

## Lizenz

[AGPL-3.0](LICENSE). Du darfst die Software nutzen, lesen, ändern und weitergeben. Wer eine geänderte Fassung als Dienst für andere betreibt, gibt seine Änderungen unter derselben Lizenz weiter.

Trixnity, sqlitenity und ZXing stehen unter Apache-2.0. Synapse und Element haben eigene Lizenzen und sind nicht Teil dieses Repositorys.
