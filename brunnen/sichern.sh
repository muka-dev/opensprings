#!/bin/sh
# Sichert Datenbank, Dateien, Einstellungen und Schlüssel nach sicherung/ (die letzten 14 bleiben).
# Die Datei ist NICHT verschlüsselt und enthält den Schlüssel des Brunnens: wie ein Passwort behandeln
# und zusätzlich an einen Ort außerhalb dieses Servers kopieren.
set -eu
cd "$(dirname "$0")"
umask 077
mkdir -p sicherung
ziel="sicherung/brunnen-$(date +%Y%m%d-%H%M%S).tar.gz"
trap 'rm -f "$ziel.teil"; docker compose exec -T synapse rm -f /data/sicherung.db >/dev/null 2>&1 || true' EXIT
# Stimmige Kopie der Datenbank im laufenden Betrieb
docker compose exec -T synapse python -c "
import os, sqlite3
os.umask(0o077)
q = sqlite3.connect('/data/homeserver.db'); z = sqlite3.connect('/data/sicherung.db')
q.backup(z); z.close()"
docker compose exec -T synapse tar -C /data -cz --exclude='./homeserver.db*' --exclude='./synapse.log*' . > "$ziel.teil"
mv "$ziel.teil" "$ziel"
cp .env sicherung/env
ls -1 sicherung/brunnen-*.tar.gz | head -n -14 | xargs -r rm -f
echo "Gesichert: $ziel"
