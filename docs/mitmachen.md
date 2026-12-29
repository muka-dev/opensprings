# Mitmachen

Schön, dass du hier bist. OpenSprings ist klein und jung, jede Hilfe fällt auf.

## Ohne Code

- **Ausprobieren und erzählen, wo es hakt.** Ein Issue mit „Ich habe X erwartet und Y bekommen“ ist Gold wert. Bitte Gerät und Android-Version dazuschreiben.
- **Texte verbessern.** Die App und diese Seiten sollen ohne Fachwörter auskommen. Wenn du etwas zweimal lesen musstest, ist das unser Fehler und ein guter Hinweis.
- **Übersetzen.** Die Oberfläche ist deutsch, die Dokumentation auch. Englisch fehlt als Erstes.
- **Einen Brunnen betreiben** und aufschreiben, was in der Anleitung gefehlt hat.

## Mit Code

Der Aufbau der App, die Befehle zum Bauen und die Tests stehen in [`app/README.md`](../app/README.md). Drei Dinge sind uns wichtig:

1. **Erst der Test, dann der Code.** Die Tests laufen gegen einen lokalen Testbrunnen und nie gegen einen echten Server.
2. **Keine eigene Kryptografie.** Verschlüsselung kommt aus Trixnity und vodozemac. Änderungen daran gehören dorthin.
3. **Klein bleiben.** Die App soll sich anfühlen wie ein Teil des Systems: leicht, sauber, schnell. Eine neue Funktion muss ihren Platz verdienen. Frag gern vorher in einem Issue, bevor du viel Arbeit hineinsteckst.

Für einen Pull Request:

- Ein Thema je Pull Request.
- Beschreibe, was sich für Menschen ändert, die die App benutzen, und wie du es geprüft hast.
- Berührt die Änderung etwas aus dem [Bedrohungsmodell](../app/docs/bedrohungsmodell.md), trag es dort nach.
- Keine Passwörter, Schlüssel, Signaturdateien oder echten Serveradressen mit Zugang im Repository. Auch nicht in Tests.

Mit deinem Beitrag stellst du ihn unter die [AGPL-3.0](../LICENSE), wie den Rest.

## Sicherheitslücken

Nicht öffentlich mit Einzelheiten. Der Weg steht in [Sicherheit und Grenzen](sicherheit.md#eine-lücke-melden).

## Ton

Drei Bitten:

1. Wir reden miteinander und nicht übereinander.
2. Niemand weiß es besser, nur weil er länger dabei ist. Fragen sind willkommen, auch einfache.
3. Kritik gilt der Sache.

Wer das wiederholt missachtet, wird gebeten zu gehen.
