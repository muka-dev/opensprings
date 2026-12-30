# Dein eigener Brunnen

Matrix-Server, Weboberfläche und Einladungsseite in einem Ordner. Das Zertifikat kommt von selbst.

## Du brauchst
- Einen eigenen Server mit Docker und Docker Compose (rund 1 GB freier Arbeitsspeicher).
- Eine Adresse wie `brunnen.example.org`, deren DNS-Eintrag auf den Server zeigt.
- Die Ports 80 und 443 frei und offen. Läuft dort schon ein Webserver, passt dieses Paket nicht ohne Umbau.

**Die Adresse steht in jeder Kontoadresse und lässt sich später nicht ändern.**

## Starten
Repository holen:
```sh
git clone https://github.com/muka-dev/opensprings.git
cd opensprings/brunnen
cp .env.example .env
```
Adresse und Namen eintragen:
```sh
nano .env
```
Starten:
```sh
docker compose up -d
```
Nach ein bis zwei Minuten läuft der Brunnen unter deiner Adresse.

## Konten anlegen
Selbst anmelden kann sich niemand. Das Passwort wird abgefragt:
```sh
./konto.sh anna
```

## Sichern
```sh
./sichern.sh
```
Legt `sicherung/brunnen-DATUM.tar.gz` an (Datenbank, Dateien, Einstellungen, Schlüssel), die letzten 14 bleiben. **Die Datei ist unverschlüsselt:** wie ein Passwort behandeln. Und sie liegt auf demselben Server, also regelmäßig woanders hinkopieren, sonst hilft sie bei einem Plattenschaden nicht. Gelöschte Nachrichten stecken noch in älteren Sicherungen.

Täglich um 3:30 Uhr automatisch:
```sh
(crontab -l 2>/dev/null; echo "30 3 * * * $PWD/sichern.sh >> $PWD/sicherung.log 2>&1") | crontab -
```

## Zurückspielen
Ersetzt alle heutigen Daten und fragt vorher nach. Auf einem neuen Server zuerst wie oben starten, mit derselben Adresse:
```sh
./wiederherstellen.sh sicherung/brunnen-DATUM.tar.gz
```

## Aktualisieren
Die Fassungen von Synapse, Element und Caddy sind in `compose.yaml` festgelegt und kommen mit diesem Repository:
```sh
./sichern.sh && git pull && docker compose up -d
```

## App zum Herunterladen (optional)
Legst du eine selbst signierte APK als `einladen/opensprings.apk` ab, bietet die Einladungsseite (`https://DEINE-ADRESSE/einladen#<raum>`) sie an. Bauanleitung: [app/README.md](../app/README.md).

## Was noch fehlt
- Konten und Räume vollständig löschen: ein Konto zu schließen löscht in Synapse weder Nachrichten noch Dateien.
- Gegenseitige Prüfung von Brunnen.
- Trennung mehrerer Gemeinschaften auf einem Server.

Getestet: Start, Konto, Anmeldung, Sichern und Zurückspielen auf einem Linux-Rechner mit `localhost`. Noch nicht getestet: ein echter Server mit eigener Adresse und echtem Zertifikat. Was du als Betreiber übernimmst, steht in [Brunnen aufsetzen](../docs/brunnen-aufsetzen.md#was-du-als-betreiber-übernimmst). Name und Logo: [MARKE.md](../MARKE.md).
