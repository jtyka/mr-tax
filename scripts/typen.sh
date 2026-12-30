#!/usr/bin/env bash
# Schreibt frontend/openapi.json aus dem Backend und erzeugt daraus die TypeScript-Typen.
set -euo pipefail
cd "$(dirname "$0")/.."
scripts/test.sh -Dtest=AnwendungTest#openApiDateiPasstZumBackend -DargLine=-Dopenapi.schreiben=true
cd frontend && npm run typen
