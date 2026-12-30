# mr-tax

Steuerhelfer für Selbstständige in Deutschland. mr-tax erfasst Buchungen und berechnet daraus die Anlage EÜR und die Umsatzsteuer. Jeder Formularwert lässt sich bis zur einzelnen Rechnung aufklappen.

> **Stand:** Das Grundgerüst steht: Anmeldung, Datenbank, Oberfläche. Buchungen und Formulare sind spezifiziert, aber noch nicht gebaut.

## Starten

Nötig ist nur Docker mit Compose.

```bash
scripts/einrichten.sh     # einmalig: Benutzer und Passwort festlegen
docker compose up -d
```

Danach läuft mr-tax unter <http://localhost:8090> und startet mit dem Rechner automatisch. Es ist nur auf diesem Rechner erreichbar.

## Technik

| Teil | Eingesetzt |
|---|---|
| Backend | Java 25, Spring Boot 4.2, PostgreSQL, Flyway |
| Frontend | React, TypeScript, Vite, Tailwind, shadcn/ui, TanStack Router und Query |
| Betrieb | Docker Compose, Konfiguration nur über Umgebungsvariablen |

- Spring Boot liefert das gebaute Frontend mit aus.
- Beträge sind `BigDecimal` und stehen im JSON als String.
- Die TypeScript-Typen entstehen aus der OpenAPI-Beschreibung. Ein Test schlägt fehl, wenn beide auseinanderlaufen.

## Entwickeln

```bash
scripts/test.sh                 # Backend-Tests, ohne lokales Java 25
scripts/typen.sh                # nach Änderungen an der API
cd frontend && npm ci && npm test
npm run dev                     # Oberfläche mit Proxy auf Port 8090
```

## Dokumentation

- [Konzept](docs/konzept.md): Datenmodell, Regeln, Architektur
- [Steuerthemen](docs/themen.md): Specs mit Rechenbeispielen

Konzept, Specs und Code entstehen gemeinsam mit [Claude Code](https://claude.com/claude-code).

## Hinweis

mr-tax ist ein privates Projekt und keine Steuerberatung.
