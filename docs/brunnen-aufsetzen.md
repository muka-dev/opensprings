# Brunnen aufsetzen

Ein Brunnen ist ein Matrix-Server mit vorsichtigen Voreinstellungen, einer Weboberfläche und einer Einladungsseite. Diese Seite beschreibt, wie der laufende Testbrunnen eingerichtet ist, damit du es nachbauen kannst.

**Ehrlich vorweg:** Ein Paket, das mit einem Befehl startet, liegt noch nicht in diesem Repository. Die Auszüge unten stammen aus dem Testbrunnen und laufen dort. Als eigenständiges Paket auf einem fremden Server sind sie noch nicht geprüft. Rechne mit ein bis zwei Stunden und etwas Erfahrung mit Docker.

## Was du brauchst

- Einen Server mit Docker und Docker Compose. Der Testbrunnen läuft auf einem kleinen Mietserver; Synapse ist dort auf 768 MB Arbeitsspeicher begrenzt.
- Eine eigene Adresse, zum Beispiel `brunnen.example.org`, die auf den Server zeigt.
- Die Ports 80 und 443 offen. Sonst nichts.

**Überlege dir die Adresse gut.** Sie steht in jeder Kontoadresse (`@anna:brunnen.example.org`) und lässt sich später nur ändern, wenn man von vorn anfängt.

## Die Bausteine

| Baustein | Aufgabe | Fassung im Testbrunnen |
|---|---|---|
| [Synapse](https://github.com/element-hq/synapse) | Matrix-Server, hält Konten und Räume | 1.167.1 |
| [Element Web](https://github.com/element-hq/element-web) | Oberfläche im Browser | 1.12.38 |
| [Caddy](https://caddyserver.com) | holt das Zertifikat selbst, sperrt, was nicht nach außen soll | 2 |
| Einladungsseite | zwei statische Dateien, führt vom QR-Code in den Raum | folgt in diesem Repository |

## Die Voreinstellungen

Das ist der Kern. Diese Zeilen hängt der Testbrunnen bei jedem Start an die `homeserver.yaml` von Synapse:

```yaml
public_baseurl: https://brunnen.example.org/
# Niemand meldet sich selbst an. Konten legt nur der Betreiber an.
enable_registration: false
allow_guest_access: false
# Jeder neue Raum ist verschlüsselt.
encryption_enabled_by_default_for_room_type: all
# Kein Verbund mit anderen Matrix-Servern.
federation_domain_whitelist: []
suppress_key_server_warning: true
# Mitglieder finden einander über die Suche.
user_directory:
  enabled: true
  search_all_users: true
# Öffentliche Räume stehen im Raumverzeichnis. Lesen kann es nur, wer ein Konto hat.
room_list_publication_rules:
  - action: allow
allow_public_rooms_without_auth: false
allow_public_rooms_over_federation: false
```

Warum so:

- **Keine Selbstanmeldung.** Ein Brunnen ist ein Raum für eingeladene Menschen. Offene Anmeldung zieht Spam an und macht dich zum Betreiber eines öffentlichen Dienstes.
- **Kein Verbund.** Der Testbrunnen redet mit keinem anderen Matrix-Server. Das hält ihn überschaubar. Der Preis: Ohne Verbund gibt es keinen Umzug von Räumen auf einen anderen Brunnen, siehe unten.
- **Jeder findet jeden.** `search_all_users` passt, wenn auf dem Server eine einzige Gemeinschaft lebt. Teilen sich mehrere Gemeinschaften einen Server, gehört der Schalter aus.

## Die Tür

Caddy lässt nur die Schnittstelle für Apps durch. Der Verbund und die Verwaltung von Synapse bleiben von außen zu:

```caddyfile
brunnen.example.org {
    encode zstd gzip
    header {
        Strict-Transport-Security "max-age=31536000"
        X-Content-Type-Options nosniff
        Referrer-Policy no-referrer
        X-Robots-Tag "noindex, nofollow"
        -Server
    }
    @gesperrt path /_matrix/federation/* /_matrix/key/* /_synapse/*
    handle @gesperrt {
        respond "Not found" 404
    }
    handle /_matrix/* {
        request_body {
            max_size 50MB
        }
        reverse_proxy synapse:8008
    }
    handle {
        reverse_proxy element:80
    }
}
```

Synapse und Element haben keine eigenen Ports nach außen. Sie hängen nur im selben Docker-Netz wie Caddy.

## Die Weboberfläche

Element bekommt eine `config.json`, die auf den eigenen Brunnen zeigt und fremde Server ausblendet:

```json
{
  "default_server_config": {
    "m.homeserver": { "base_url": "https://brunnen.example.org", "server_name": "brunnen.example.org" }
  },
  "disable_custom_urls": true,
  "disable_guests": true,
  "brand": "Brunnen",
  "default_country_code": "DE",
  "show_labs_settings": false
}
```

## Konten anlegen

Auf dem Server, im Container von Synapse. Das Passwort wird abgefragt und steht in keiner Datei:

```sh
docker exec -it NAME-DES-SYNAPSE-CONTAINERS register_new_matrix_user -c /data/homeserver.yaml -u anna --no-admin http://localhost:8008
```

## Prüfen

```sh
curl -s https://brunnen.example.org/_matrix/client/versions | head -c 80
```

Kommt eine Liste von Versionen zurück, steht der Brunnen. Diese Adresse muss dagegen 404 liefern:

```sh
curl -s -o /dev/null -w "%{http_code}\n" https://brunnen.example.org/_synapse/admin/v1/server_version
```

## Was du als Betreiber übernimmst

- **Du kannst mehr sehen als die anderen.** Metadaten ohnehin, und solange die App keine Geräte prüft, könntest du theoretisch auch mitlesen. Sag das deinen Leuten. Näheres in [Sicherheit und Grenzen](sicherheit.md).
- **Du sicherst die Daten.** Alles liegt im Daten-Volume von Synapse, auch der Schlüssel, mit dem sich der Server ausweist. Ohne Sicherung ist nach einem Plattenschaden alles weg.
- **Du hältst die Software aktuell.** Synapse und Element bekommen regelmäßig Sicherheitsupdates.
- **Du bist Ansprechperson**, wenn im Raum etwas schiefläuft. Benenne eine zweite Person mit Zugang, falls du ausfällst.
- **Du bist Anbieter eines Dienstes.** Was daraus rechtlich folgt (Impressum, Datenschutz, Umgang mit Meldungen), hängt von deinem Land und deiner Lage ab. Dieses Projekt gibt dazu keine Rechtsauskunft.

## Was beim Umzug gilt

Wir haben es am Prototyp ausprobiert, und das Ergebnis ist ernüchternd:

- **Konten ziehen nicht um.** Matrix kann Konten bisher nicht von einem Server zum anderen mitnehmen. Auf dem neuen Brunnen bekommt jeder ein neues Konto.
- **Ein Raum überlebt nur, wenn vorher ein zweiter Brunnen dabei war** und dort jemand den Raum verwaltet. Das setzt Verbund zwischen den beiden voraus.
- **Der alte Verlauf kommt nur mit Handarbeit mit.**

Wer von Anfang an eine eigene Adresse und einen eigenen Server hat, zieht dagegen mit allem um: Daten-Volume sichern, auf dem neuen Server einspielen, Adresse umstellen.

## Hosting

Ein fertiges Hosting-Angebot gibt es noch nicht. Sobald es eines gibt, steht es hier, zusammen mit anderen Anbietern, die Matrix-Server betreiben. OpenSprings soll an keinem einzelnen Hoster hängen.
