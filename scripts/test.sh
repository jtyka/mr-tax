#!/usr/bin/env bash
# Backend-Tests mit JDK 25 im Container. Zusätzliche Argumente gehen an Maven.
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p .cache/m2
export BENUTZER_ID=$(id -u) GRUPPEN_ID=$(id -g)
trap 'docker compose -f compose.test.yaml down --volumes >/dev/null 2>&1' EXIT
docker compose -f compose.test.yaml run --rm maven \
  mvn -B -ntp -Dmaven.repo.local=/projekt/.cache/m2 -Duser.home=/projekt/.cache test "$@"
