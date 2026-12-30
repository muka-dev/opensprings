#!/bin/sh
# Erzeugt beim ersten Start die Einstellungen im Volume und startet dann den Matrix-Server.
set -e
case "$SYNAPSE_SERVER_NAME" in
  ""|brunnen.example.org) echo "Bitte in .env die eigene BRUNNEN_ADRESSE eintragen." >&2; exit 1 ;;
esac
if [ -f /data/homeserver.yaml ] && ! grep -Eq "^server_name: [\"']?$SYNAPSE_SERVER_NAME[\"']?$" /data/homeserver.yaml; then
  echo "Die BRUNNEN_ADRESSE wurde geändert. Das geht nicht: Sie steht in jedem Konto. Alte Adresse wieder eintragen." >&2
  exit 1
fi
if [ ! -f /data/homeserver.yaml ]; then
  /start.py generate
  # Nur IPv4 im Container, damit der Start nicht an fehlendem IPv6 scheitert
  sed -i "s/^    type: http$/    type: http\n    bind_addresses: ['0.0.0.0']/" /data/homeserver.yaml
fi
# Die Voreinstellungen werden bei jedem Start neu geschrieben, damit Änderungen aus dem Repo
# auch bei bestehendem Volume ankommen. Alles ab der Markierung gehört dieser Datei.
sed -i '/^# --- Brunnen: Voreinstellungen ---$/,$d' /data/homeserver.yaml
cat >> /data/homeserver.yaml <<YAML
# --- Brunnen: Voreinstellungen ---
public_baseurl: https://${SYNAPSE_SERVER_NAME}/
# Niemand meldet sich selbst an, Konten legt nur der Betreiber auf dem Server an
enable_registration: false
allow_guest_access: false
encryption_enabled_by_default_for_room_type: all
# Kein Verbund mit anderen Matrix-Servern
federation_domain_whitelist: []
suppress_key_server_warning: true
# Protokoll in /data/synapse.log, nach 7 Tagen gelöscht
log_config: /huelle/log.config
# IP-Verlauf nach 14 Tagen löschen (die letzte IP je Gerät bleibt bis zum Abmelden)
user_ips_max_age: 14d
# Wen die Suche zeigt, steuert BRUNNEN_SUCHE_ALLE in .env
user_directory:
  enabled: true
  search_all_users: ${BRUNNEN_SUCHE_ALLE:-false}
# Öffentliche Räume dürfen ins Raumverzeichnis. Lesen kann es nur, wer hier ein Konto hat.
room_list_publication_rules:
  - action: allow
allow_public_rooms_without_auth: false
allow_public_rooms_over_federation: false
YAML
exec /start.py
