# Fahrplan

Was als Nächstes kommt, in der Reihenfolge, in der wir es für richtig halten. Ohne Termine: Das Projekt tragen sehr wenige Menschen, und ein Datum, das wir nicht halten, hilft niemandem.

## Stand heute

Fassung 0.4.0 der App läuft auf einem Gerät gegen den Testbrunnen: anmelden, beitreten, verschlüsselt lesen und schreiben, Mitteilungen ohne Google, Widget, Einladung per Link und QR-Code. Fassung 0.5.0 ist gebaut und getestet, der Probelauf auf einem Gerät steht aus.

## Als Nächstes

**Vertrauen**

- [ ] Geräte gegenseitig prüfen. Das ist die wichtigste Lücke, siehe [Sicherheit und Grenzen](sicherheit.md).
- [ ] Anzeige je Raum, ob er verschlüsselt ist.
- [ ] Prüfsummen für alle Abhängigkeiten beim Bauen.
- [ ] Fingerabdruck des Signierschlüssels auf der Download-Seite.

**App**

- [x] Aktualisierung aus der App heraus, als Schalter (0.5.0).
- [x] Widget mit gestapelten Nachrichten (0.5.0).
- [x] Lizenzen der verwendeten Bibliotheken in der App (0.5.0).
- [ ] Schlüsselsicherung, damit der Verlauf ein Abmelden übersteht.
- [ ] Räume in der App anlegen, Bilder schicken.
- [ ] Englische Oberfläche.

**Brunnen**

- [x] [Server-Paket](../brunnen/README.md): ein Ordner, ein Befehl. Probe auf einem echten Server steht aus.
- [x] Einladungsseite in diesem Repository.
- [x] Sicherung und Wiederherstellung, als Skript mit Anleitung.
- [ ] Trennung mehrerer Gemeinschaften auf einem Server.

## Später, und noch offen

- iOS. Die gemeinsame Logik ist in Kotlin Multiplatform geschrieben, eine iOS-Oberfläche gibt es nicht.
- Verbund zwischen Brunnen, damit Räume einen Umzug überstehen.
- Gegenseitige Prüfung von Brunnen: Ein Brunnen veröffentlicht, wie er eingestellt ist, ein anderer prüft das nach.
- Unabhängige Sicherheitsprüfung.
- Ein App-Laden. Bisher bewusst keiner.

## Was wir nicht vorhaben

- Werbung, Rangfolgen, Reichweitenzahlen.
- Ein Ersatz für die großen Plattformen zu sein. Ein Brunnen kommt dazu.
- Räume für Tausende. Wird es zu groß, wird geteilt.

Etwas fehlt, das dir wichtig ist? Schreib ein Issue. Wie, steht unter [Mitmachen](mitmachen.md).
