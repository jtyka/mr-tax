#!/usr/bin/env bash
# Legt einmalig die Datei .env mit Zugangsdaten an.
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -e .env ]]; then
  echo ".env gibt es schon. Bitte von Hand ändern oder vorher umbenennen." >&2
  exit 1
fi
read -rp "Benutzername für mr-tax: " benutzer
if [[ ! $benutzer =~ ^[A-Za-z0-9._-]+$ ]]; then
  echo "Erlaubt sind Buchstaben, Ziffern, Punkt, Unterstrich und Bindestrich." >&2
  exit 1
fi
read -rsp "Passwort (mindestens 12 Zeichen): " passwort; echo
read -rsp "Passwort wiederholen: " wiederholung; echo
[[ $passwort == "$wiederholung" ]] || { echo "Die Passwörter sind verschieden." >&2; exit 1; }
[[ ${#passwort} -ge 12 ]] || { echo "Das Passwort ist zu kurz." >&2; exit 1; }

docker build -t mr-tax .
hash=$(printf '%s\n' "$passwort" | docker run --rm -i mr-tax passwort-hash)
umask 077
cat > .env <<ENDE
DB_PASSWORD=$(openssl rand -hex 24)
APP_USER=$benutzer
APP_PASSWORD_HASH='$hash'
APP_PORT=8090
TZ=Europe/Berlin
ENDE
echo "Fertig. Starten mit: docker compose up -d"
