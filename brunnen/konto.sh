#!/bin/sh
# Legt ein Konto an, das Passwort wird abgefragt:  ./konto.sh anna
set -eu
cd "$(dirname "$0")"
[ $# -eq 1 ] || { echo "Aufruf: $0 NAME" >&2; exit 2; }
exec docker compose exec synapse register_new_matrix_user -c /data/homeserver.yaml -u "$1" --no-admin http://localhost:8008
