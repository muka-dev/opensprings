#!/bin/sh
# Spielt eine Sicherung zurück und ERSETZT dabei alle heutigen Daten:  ./wiederherstellen.sh sicherung/brunnen-....tar.gz
set -eu
cd "$(dirname "$0")"
[ $# -eq 1 ] && [ -f "$1" ] || { echo "Aufruf: $0 sicherung/brunnen-DATUM.tar.gz" >&2; exit 2; }
# Erst prüfen, dann löschen
inhalt=$(tar -tzf "$1")
for f in ./homeserver.yaml ./sicherung.db; do
  echo "$inhalt" | grep -qx "$f" || { echo "Keine gültige Sicherung: $f fehlt" >&2; exit 1; }
done
printf 'Alle heutigen Konten, Räume und Nachrichten werden ersetzt. Zum Fortfahren "ja" tippen: '
read -r antwort
[ "$antwort" = ja ] || { echo "Abgebrochen."; exit 1; }
docker compose stop synapse
docker compose run --rm --no-deps -T --entrypoint sh synapse -c \
  'find /data -mindepth 1 -delete && tar -xz -C /data && mv /data/sicherung.db /data/homeserver.db && chown -R 991:991 /data' < "$1"
docker compose up -d
echo "Zurückgespielt: $1"
