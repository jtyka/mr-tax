# mr-tax: Konzept

Stand: 30.12.2026. Das Grundgerüst steht, die Fachlogik folgt.

mr-tax erfasst die Buchungen eines Betriebs und berechnet daraus die Anlage EÜR und die Umsatzsteuer. Jeder Formularwert lässt sich bis zu den einzelnen Buchungen, Zahlungen und Belegen aufklappen.

## 1. Umfang der ersten Version

| Enthalten | Nicht enthalten |
|---|---|
| Anlage EÜR mit Anlagenverzeichnis (Grundlage der Anlage AVEÜR) | Bilanzierung, Personengesellschaften, Körperschaften |
| Umsatzsteuer-Voranmeldung (USt 1 A) | Land- und Forstwirtschaft (§ 24 UStG) |
| Umsatzsteuererklärung (USt 2 A) | Differenzbesteuerung, Reiseleistungen, Dreiecksgeschäfte, OSS |
| Dauerfristverlängerung mit Sondervorauszahlung | Vorsteuerberichtigung nach § 15a UStG |
| CSV-Bankimport, manuelle Erfassung, Belege | Zusammenfassende Meldung, Rechnungsstellung |
| Regelbesteuerung (Ist und Soll) und Kleinunternehmer | Direkte Übermittlung an ELSTER (siehe Abschnitt 8) |

Felder, die mr-tax nicht berechnet, erscheinen im Formular als **„nicht unterstützt“** und nie als 0. Sonst wäre nicht erkennbar, ob ein Sachverhalt fehlt oder tatsächlich nicht vorliegt.

Welche Ausgaben und Einnahmen tatsächlich gebaut werden, steht in [themen.md](themen.md). Diese Liste hat Vorrang vor den Tabellen in Abschnitt 5.

## 2. Leitentscheidungen

1. **Nachvollziehbarkeit entsteht beim Rechnen.** Die Berechnung liefert zu jedem Formularwert die Liste seiner Beiträge. Der Wert ist die Summe dieser Beiträge. Es gibt keine zweite Abfrage, die den Nachweis nachträglich rekonstruiert und abweichen könnte.
2. **Drei Daten pro Vorgang.** Leistungsdatum, Rechnungsdatum und Zahlungsdatum werden getrennt geführt, weil EÜR, Umsatzsteuer und Vorsteuer an unterschiedliche Zeitpunkte anknüpfen.
3. **Formulare sind versionierte Daten.** Zeilen, Kennzahlen und Grenzwerte liegen pro Formular und Jahr in einer YAML-Datei im Repo. Eine Änderung ist damit im Git-Diff sichtbar und durch Tests abgesichert.
4. **Abgegebenes ist unveränderlich.** Ein abgegebenes Formular wird mit allen Beiträgen eingefroren. Korrekturen laufen über eine berichtigte Fassung.
5. **Gerechnet wird nur im Backend.** Das Frontend zeigt Beträge an und rechnet nicht mit ihnen.

## 3. Welcher Zeitpunkt zählt?

| Größe | Maßgeblich | Beispiel: Rechnung März, Zahlung April |
|---|---|---|
| EÜR: Einnahmen und Ausgaben | Zahlung (§ 11 EStG) | April |
| Umsatzsteuer bei Ist-Versteuerung | Zahlungseingang (§ 20 UStG) | April |
| Umsatzsteuer bei Soll-Versteuerung | Leistung, bei Anzahlung die Zahlung | März |
| Vorsteuer | Leistung erhalten und Rechnung liegt vor | März |
| Anlagegüter in der EÜR | Abschreibung ab Anschaffung | verteilt über die Nutzungsdauer |

Auch bei Ist-Versteuerung folgt die Vorsteuer also nicht der eigenen Zahlung. In der EÜR (Zeile 58) zählt die Vorsteuer dagegen erst mit der Zahlung.

### 10-Tage-Regel für Umsatzsteuerzahlungen

Eine Vorauszahlung für das Vorjahr, die innerhalb von 10 Tagen nach Jahresbeginn **fällig und gezahlt** ist, gehört in die EÜR des Vorjahres. Dasselbe gilt spiegelbildlich für Erstattungen. Bei Dauerfristverlängerung ist die Dezember-Vorauszahlung erst am 10. Februar fällig, die Regel greift dann nicht. Die Zuordnung erscheint im Nachweis als eigene Begründung.

## 4. Datenmodell

```text
betrieb ─┬─ steuerprofil (pro Jahr: Besteuerungsart, Kleinunternehmer,
         │                Voranmeldungszeitraum, Dauerfrist)
         ├─ bankkonto ── import_lauf ── bankumsatz
         │                                  │
         │                               zahlung
         │                                  │
         ├─ buchung ── buchungszeile ───────┘
         │     └── beleg (n:m)     │
         │                    anlagegut ── abschreibung
         │
         └─ formular ── formularwert ── beitrag ──► buchungszeile | zahlung
                                                    | abschreibung | formularwert
```

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `bankumsatz` | Rohdaten aus der CSV | Unveränderlich. Status: offen, zugeordnet, privat |
| `buchung` | Geschäftsvorfall mit Leistungs- und Rechnungsdatum, Partner, Text | Status: Entwurf, gebucht, storniert |
| `buchungszeile` | Kategorie, Steuerfall, Netto, Umsatzsteuer, abziehbare Vorsteuer | Mehrere Zeilen für gemischte Rechnungen |
| `zahlung` | Datum, Betrag, Verweis auf Buchung und optional Bankumsatz | Erlaubt Teil-, Sammel- und Privatzahlungen |
| `anlagegut` | Anschaffungskosten, Nutzungsdauer, Methode, Abgang | Verweist auf die Buchungszeile der Anschaffung |
| `beleg` | Dateiname, Typ, SHA-256, Ablagepfad | Datei im Volume, Metadaten in der Datenbank |
| `formular` | Typ, Zeitraum, Regelversion, Status, Fassung | Abgegebene Fassungen sind gesperrt |
| `formularwert` | Zeile, Kennzahl, Rohsumme, gerundeter Wert | Eindeutig je Formular und Feldschlüssel |
| `beitrag` | Betrag, Vorzeichen, Begründung, genau eine Quelle | Per CHECK-Constraint genau ein Fremdschlüssel |
| `aenderung` | Wer, wann, was, alter und neuer Wert | Nur anfügen |

Beträge sind `NUMERIC(14,2)`, in Java `BigDecimal`.

**Teilzahlungen** verteilen sich anteilig auf die Zeilen und auf Netto und Steuer. Cent-Reste gehen an die größten Restwerte, damit die Summe immer exakt der Zahlung entspricht.

**Änderungen:** Eine Buchung bleibt bearbeitbar, bis sie in ein abgegebenes Formular eingeflossen ist. Danach sind nur noch Storno und Neubuchung möglich.

### Erfassungswege

- **CSV-Import:** Vorlagen pro Bank legen Spalten, Trennzeichen, Zeichensatz und Zahlenformat fest. Vor der Übernahme gibt es eine Vorschau.
- **Dubletten:** Der Fingerabdruck besteht aus Konto, Datum, Betrag, Partner und Verwendungszweck. Identische Zeilen *innerhalb* einer Datei sind echte Umsätze und erhalten eine laufende Nummer. Zeilen, die schon aus einer früheren Datei bekannt sind, werden übersprungen und angezeigt.
- **Zuordnungsregeln:** Etwa „Partner enthält X → Kategorie Y“. Sie erzeugen nur Vorschläge, die bestätigt werden müssen.
- **Belege:** PDF, JPEG, PNG und XML (E-Rechnung). Automatisches Auslesen: siehe [Belege auslesen](themen/beleg-erkennung.md).

## 5. Regelwerk

Eine Buchungszeile trägt zwei fachliche Merkmale. Die **Kategorie** bestimmt die EÜR-Zeile, der **Steuerfall** die Umsatzsteuer-Kennzahlen.

### Steuerfälle

Kennzahlen laut Vordrucken 2027. In Klammern steht die Zeile.

| Steuerfall | Voranmeldung | Jahreserklärung |
|---|---|---|
| Umsatz 19 % | 81 (13) | 177 (24) |
| Umsatz 7 % | 86 (14) | 275 (27) |
| Umsatz 0 % (Photovoltaik) | 87 (15) | 157 (30) |
| Innergemeinschaftliche Lieferung | 41 (19) | 741 (42) |
| Ausfuhrlieferung | 43 (22) | 752 (45) |
| Umsatz, bei dem der Kunde die Steuer schuldet (Inland) | 60 (34) | 209 (76) |
| Sonstige Leistung an EU-Unternehmen | 21 (35) | 721 (80) |
| Übrige nicht steuerbare Umsätze | 45 (36) | 205 (81) |
| Innergemeinschaftlicher Erwerb 19 % | 89 (25), Vorsteuer 61 (39) | 781 (57), Vorsteuer 761 (86) |
| Innergemeinschaftlicher Erwerb 7 % | 93 (26), Vorsteuer 61 (39) | 793 (58), Vorsteuer 761 (86) |
| § 13b: Leistung aus dem EU-Ausland | 46/47 (30), Vorsteuer 67 (41) | 846/847 (71), Vorsteuer 467 (89) |
| § 13b: andere Leistungen | 84/85 (32), Vorsteuer 67 (41) | 877/878 (73), Vorsteuer 467 (89) |
| Eingangsrechnung mit Vorsteuer | 66 (38) | 320 (85) |
| Einfuhrumsatzsteuer | 62 (40) | 762 (87) |
| Ohne Vorsteuerabzug | – | – |

Ergebnisfelder: Vorauszahlung oder Überschuss **83 (50)**, Abzug der Sondervorauszahlung **39 (49)**, verbleibende Umsatzsteuer **816 (124)**, Abschlusszahlung oder Erstattung **820 (126)**.

Unentgeltliche Wertabgaben stehen in der Voranmeldung zusammen mit den Umsätzen, in der Jahreserklärung aber getrennt (178/179, 195/196). Sie brauchen deshalb von Anfang an eigene Steuerfälle.

### Wichtige EÜR-Felder

Zeilen und Kennzahlen laut Vordruck 2026.

| Inhalt | Zeile | Kennzahl |
|---|---|---|
| Einnahmen als Kleinunternehmer | 12 | 111 |
| Umsatzsteuerpflichtige Einnahmen, netto | 15 | 112 |
| Steuerfreie, nicht steuerbare und § 13b-Einnahmen | 16 | 103 |
| Vereinnahmte Umsatzsteuer | 17 | 140 |
| Vom Finanzamt erstattete Umsatzsteuer | 18 | 141 |
| Waren und Material / Fremdleistungen | 29 / 30 | 100 / 110 |
| AfA immaterielle / bewegliche Wirtschaftsgüter | 33 / 34 | 131 / 130 |
| Geringwertige Wirtschaftsgüter | 37 | 132 |
| Miete für Geschäftsräume | 40 | 150 |
| Telekommunikation | 44 | 280 |
| Fortbildung / Rechts- und Steuerberatung | 46 / 47 | 281 / 194 |
| Laufende EDV-Kosten / Arbeitsmittel | 51 / 52 | 228 / 229 |
| Gezahlte Vorsteuer | 58 | 185 |
| An das Finanzamt gezahlte Umsatzsteuer | 59 | 186 |
| Bewirtung, nicht abziehbar / abziehbar | 64 | 165 / 175 |
| Tagespauschale für die häusliche Wohnung | 67 | 163 |
| Summe Einnahmen / Summe Ausgaben | 23 / 76 | 159 / 199 |
| Steuerpflichtiger Gewinn oder Verlust | 98 | 219 |

**Kennzahlen sind in der EÜR nicht eindeutig.** 111 steht zum Beispiel für die Betriebsbeendigung (Zeile 10) und für Einnahmen als Kleinunternehmer (Zeile 12). Der Feldschlüssel besteht deshalb aus Formular, Jahr, Abschnitt und Kennzahl.

### Grenzwerte und Sonderregeln

| Regel | Wert |
|---|---|
| Geringwertiges Wirtschaftsgut | bis 800 € netto, über 250 € mit Eintrag im Verzeichnis |
| Sammelposten (Wahlrecht, einheitlich pro Jahr) | über 250 € bis 1.000 € |
| Computerhardware und Software | Nutzungsdauer von 1 Jahr zulässig |
| Bewirtung | 70 % abziehbar, Vorsteuer bleibt abziehbar |
| Kleinunternehmer | Vorjahr bis 25.000 €, laufendes Jahr bis 100.000 € |
| Sondervorauszahlung bei monatlicher Abgabe | 1/11 der Vorauszahlungen des Vorjahres |

### Aufbau einer Regeldatei

`backend/src/main/resources/regelwerk/ustva-2027.yaml`:

```yaml
formular: USTVA
jahr: 2027
quelle: BMF-Schreiben vom 18.12.2026, III C 3 - S 7344/00039/008/033
felder:
  - schluessel: umsatz-19
    zeile: 13
    kennzahl: "81"
    art: BEMESSUNGSGRUNDLAGE
    steuerfaelle: [UMSATZ_19, WERTABGABE_LIEFERUNG_19, WERTABGABE_LEISTUNG_19]
    rundung: VOLLE_EURO
  - schluessel: umsatz-19-steuer
    zeile: 13
    art: STEUER
    formel: { feld: umsatz-19, satz: "0.19" }
```

## 6. Kernfeature: vom Formularwert zur Buchung

```text
Kennzahl 83 ─► Kennzahl 81 ─► Rechnung A ─► Zahlung 15.02. ─► Bankumsatz
  323,00         3.000           1.000,50       1.190,60         + Beleg-PDF
```

Ein Formularwert entsteht auf eine von zwei Arten:

- **Summe:** Er hat Beiträge aus Buchungszeilen, Zahlungen oder Abschreibungen.
- **Formel:** Er verweist auf andere Formularwerte, etwa Zeile 45 = Zeile 37 minus Zeilen 38 bis 44.

Jeder Beitrag nennt seinen Grund im Klartext, zum Beispiel „Ist-Versteuerung: Zahlung am 15.02.2027 liegt im Zeitraum“. Rundungen sind ein eigener, sichtbarer Schritt.

### Invarianten

Das Backend prüft sie bei jeder Berechnung. Bei einem Verstoß gibt es einen Fehler und kein Formular.

1. Die Summe der Beiträge entspricht exakt der Rohsumme des Felds.
2. Der gerundete Wert folgt allein aus Rohsumme und Rundungsregel.
3. Jede gebuchte Zeile im Zeitraum ist in einem Feld enthalten oder steht mit Grund in der Liste **„Nicht berücksichtigt“**.

Punkt 3 beantwortet auch die umgekehrte Frage: Warum fehlt eine Buchung im Formular?

### Durchgerechnetes Beispiel

Ist-Versteuerung, vierteljährliche Voranmeldung, 1. Quartal 2027:

| Vorgang | Netto | USt | Rechnung | Zahlung |
|---|---:|---:|---|---|
| A: Kundenrechnung | 1.000,50 | 190,10 | 01.02. | 15.02. |
| B: Kundenrechnung | 2.000,00 | 380,00 | 01.03. | 20.03. |
| C: Kundenrechnung | 500,00 | 95,00 | 25.03. | 08.04. |
| D: Software-Abo | 100,00 | 19,00 | 05.01. | 05.01. |
| E: Kamera, 7 Jahre Nutzungsdauer | 1.200,00 | 228,00 | 10.03. | 10.03. |

**Voranmeldung 1. Quartal**

| Feld | Rechnung | Wert |
|---|---|---:|
| 81 | A + B = 3.000,50, auf volle Euro | 3.000 |
| Steuer dazu | 3.000 × 19 % | 570,00 |
| 66 | D + E = 19,00 + 228,00 | 247,00 |
| **83** | 570,00 − 247,00 | **323,00** |

C steht unter „Nicht berücksichtigt: Zahlung erst am 08.04.“. Die gebuchte Umsatzsteuer beträgt 570,10 €. Die Differenz von 0,10 € weist mr-tax als Rundung aus.

**EÜR für das ganze Jahr** (ohne weitere Vorgänge und ohne Zahlungen ans Finanzamt, Zeilen wie 2026)

| Zeile | Rechnung | Wert |
|---|---|---:|
| 15 | A + B + C | 3.500,50 |
| 17 | 190,10 + 380,00 + 95,00 | 665,10 |
| 34 | 1.200,00 / 7 × 10/12 | 142,86 |
| 51 | D | 100,00 |
| 58 | 19,00 + 228,00 | 247,00 |
| **98** | 4.165,60 − 489,86 | **3.675,74** |

Dieses Beispiel wird der erste automatisierte Test des Rechenkerns.

## 7. Architektur

```text
mr-tax/
├── backend/        Spring Boot 4.2, Java 25, Maven
├── frontend/       React, TypeScript, Vite
├── docs/
├── Dockerfile      Frontend bauen → Backend bauen → schlankes Laufzeit-Image
└── compose.yaml    app, db, backup
```

### Backend

Pakete nach Fachlichkeit: `betrieb`, `bank`, `buchung`, `beleg`, `anlage`, `regelwerk`, `berechnung`, `formular`.

`berechnung` ist reines Java ohne Spring und ohne Datenbank. Eingabe sind Buchungen, Steuerprofil und Regeldatei, Ausgabe sind Formularwerte mit Beiträgen. Entwürfe werden bei jedem Aufruf neu berechnet, gespeichert wird erst bei der Abgabe.

| Endpunkt | Zweck |
|---|---|
| `POST /api/importe` | CSV hochladen und Vorschau erhalten |
| `POST /api/importe/{id}/uebernahme` | Geprüfte Umsätze übernehmen |
| `GET, POST /api/buchungen` | Suchen und anlegen |
| `POST /api/buchungen/{id}/storno` | Stornieren |
| `POST /api/belege` | Beleg hochladen |
| `GET /api/formulare/{typ}/{zeitraum}` | Formular mit allen Werten |
| `GET /api/formulare/{typ}/{zeitraum}/felder/{schluessel}/nachweis` | Beiträge eines Felds |
| `GET /api/formulare/{typ}/{zeitraum}/nicht-beruecksichtigt` | Ausgelassene Buchungen mit Grund |
| `POST /api/formulare/{typ}/{zeitraum}/abgabe` | Fassung einfrieren |

### Geldbeträge im JSON

- `BigDecimal` wird zentral als String ausgegeben (`"1000.50"`). Zahlen im Request werden abgelehnt.
- Im OpenAPI-Schema steht `type: string, format: decimal`. In TypeScript entsteht dadurch `string`.
- Das Frontend formatiert Beträge aus dem String. Nur Recharts bekommt Zahlen, und nur zum Zeichnen.

### Typen aus OpenAPI

springdoc erzeugt `openapi.json`, `openapi-typescript` daraus die Typen. Beide Dateien liegen im Repo. Der Build schlägt fehl, wenn sie nicht zum Backend passen.

### Frontend

| Seite | Inhalt |
|---|---|
| Übersicht | Einnahmen, Ausgaben, nächste Frist, offene Umsätze |
| Bank | Import, offene Umsätze zuordnen |
| Buchungen | Tabelle mit Filter, Bearbeitung, Belege |
| Anlagen | Verzeichnis mit Abschreibungsverlauf |
| Formulare | Darstellung in Zeilenfolge des Vordrucks, Klick auf einen Wert öffnet den Nachweis |

Zeitraum, Filter und geöffneter Nachweis stehen in der URL. So lässt sich jeder Nachweis als Lesezeichen ablegen.

### Betrieb

| Variable | Bedeutung |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Datenbankverbindung |
| `APP_USER`, `APP_PASSWORD_HASH` | Anmeldung |
| `BELEG_PFAD` | Ablage der Belege im Volume |
| `BACKUP_ZIEL` | Ordner oder SFTP-Adresse auf dem NAS |
| `BACKUP_PASSWORT` | Schlüssel für die Sicherung |
| `APP_PORT` | Port im Browser, Standard 8090 |
| `TZ` | `Europe/Berlin` |

- Auch im Heimnetz ist eine Anmeldung nötig. Die Datenbank ist nach außen nicht erreichbar.
- Alle Container starten mit dem Laptop (`restart: unless-stopped`). Kubernetes und Puppet werden nicht eingesetzt.
- Die App ist nur auf dem Laptop selbst erreichbar (`127.0.0.1`).
- Ohne vollständige Konfiguration startet die Anwendung nicht und nennt die fehlende Variable.

### Sicherung auf das NAS

1. Der Container `backup` erstellt täglich einen Datenbank-Export und sichert ihn zusammen mit den Belegen.
2. `restic` verschlüsselt alles **auf dem Laptop**, bevor es zum NAS geht. Auf dem NAS liegt nichts Lesbares.
3. War der Laptop zur geplanten Zeit aus, läuft die Sicherung nach dem nächsten Start.
4. Ist das NAS nicht erreichbar, wird es stündlich erneut versucht. Nach drei Tagen ohne Sicherung warnt mr-tax auf der Startseite.
5. Aufbewahrt werden 30 tägliche, 12 monatliche und alle jährlichen Stände.
6. Jeden Monat wird die Sicherung geprüft. Vor dem ersten echten Einsatz wird sie einmal vollständig wiederhergestellt.

**Das Passwort muss auch außerhalb des Laptops liegen**, etwa im Passwortmanager oder ausgedruckt. Ohne Passwort ist die Sicherung unbrauchbar.

### Schutz bei Diebstahl des Laptops

- Ohne Verschlüsselung der Festplatte sind Datenbank und Belege für jeden lesbar, der die Festplatte ausbaut oder von einem USB-Stick startet. Das Datenbankpasswort und die Anmeldung an mr-tax schützen davor nicht.
- Der wirksame Schutz ist eine vollständige Festplattenverschlüsselung (LUKS). Sie deckt auch Zugangsdaten, heruntergeladene Belege und Auslagerungsspeicher ab.
- Passwörter stehen nie im Code oder im Docker-Image. Sie liegen in einer `.env`-Datei, die nur der eigene Benutzer lesen darf und die nicht ins Git kommt.
- Der Zugang zum NAS bekommt einen eigenen Benutzer, der nur den Sicherungsordner sieht.

### Build und Tests

Maven läuft in einem Container mit JDK 25, lokal ist kein Java nötig. Tests nutzen eine PostgreSQL aus Compose.

- **Rechenkern:** Beispiele wie in Abschnitt 6, dazu zufällig erzeugte Buchungen gegen die Invarianten.
- **Regeldateien:** Jedes Feld hat eine Zeile, jeder Steuerfall ein Ziel, Formeln haben keine Zyklen.
- **Durchstich:** CSV importieren, buchen, Formular öffnen, bis zum Beleg klicken.

## 8. ELSTER

In der ersten Version überträgst du die Werte von Hand in Mein ELSTER. mr-tax zeigt sie dafür in der Reihenfolge des Vordrucks und exportiert sie mit Nachweis als CSV.

Die direkte Übermittlung ist mit ERiC möglich, der kostenlosen C-Bibliothek der Steuerverwaltung. Nötig sind eine Registrierung als Entwickler, eine Hersteller-ID und eine native Anbindung aus Java. Ein Anspruch auf die Registrierung besteht nicht. Ich empfehle, das erst nach einem vollständig abgerechneten Quartal anzugehen.

## 9. Umsetzung in Schritten

1. **Gerüst:** Monorepo, Docker-Build, Compose, Flyway, Anmeldung, Typgenerierung.
2. **Durchstich Voranmeldung:** Manuelle Buchung mit Zahlung, Kennzahlen 81, 66 und 83, Nachweis bis zur Buchung.
3. **Bank und Belege:** CSV-Import, Zuordnung, Upload.
4. **EÜR:** Kategorien, Anlagenverzeichnis, 10-Tage-Regel.
5. **Umsatzsteuer vollständig:** Alle Steuerfälle, Jahreserklärung, Dauerfristverlängerung.
6. **Abgabe:** Einfrieren, berichtigte Fassung, Export, Sicherung.

Schritt 2 kommt früh, weil er das Kernfeature mit wenig Fachlogik beweist.

## 10. Offene Punkte

### Deine Entscheidungen

Ausgangslage: Start mit 2026, Ist-Versteuerung, monatliche Voranmeldung, inländische Kunden mit 19 %. Vorsteuer außer § 13b erst in der Umsatzsteuererklärung ([Ausgabe](themen/ausgabe.md)). Belege werden nur lokal ausgelesen.

| Frage | Auswirkung | Annahme bis dahin |
|---|---|---|
| Ein Betrieb oder mehrere? | EÜR je Betrieb, Umsatzsteuer je Unternehmer | Ein Betrieb |
| CSV-Beispieldatei der Bank | Erste CSV-Vorlage | Datei folgt |
| Zugang zum NAS: SFTP oder Netzlaufwerk | Ziel der Sicherung | SFTP |

### Fachlich noch zu prüfen

- **Rundung:** Die Anleitung verlangt volle Euro, nennt aber keine Richtung. Das Beispiel schneidet ab. Maßgeblich ist die ELSTER-Schnittstellenbeschreibung, auch für negative Beträge.
- **Umsatzsteuer 2026:** Geprüft sind nur die Vordrucke 2027. Weil mr-tax mit 2026 startet, müssen die Vordrucke 2026 vor der Umsetzung abgeglichen werden. Das BMF nennt für 2027 außer § 24 UStG nur zeitliche und redaktionelle Änderungen.
- **EÜR 2027:** Der Vordruck lag bei der Recherche nicht vor. Der für 2026 erschien am 01.09.2026.
- **Vorsteuer ab 2028:** Nach meinem Kenntnisstand hängt der Abzug bei Rechnungen von Ist-Versteuerern dann von der Zahlung ab. Das ist noch nicht an der Quelle geprüft. Das Datenmodell deckt es ab.
- **10-Tage-Regel:** Zu klären ist der Fall, dass der 10. Januar auf ein Wochenende fällt.
- **Degressive AfA:** Laut IHK Pfalz bis 30 % für Anschaffungen vom 01.07.2025 bis 31.12.2027. Die erste Version rechnet nur linear.
- **Aufbewahrung:** Fristen und GoBD-Anforderungen sind vor dem ersten echten Einsatz zu prüfen. Sperre und Änderungsprotokoll sind vorgesehen, eine Zertifizierung ist damit nicht verbunden.

mr-tax ersetzt keine Steuerberatung. Vor der ersten echten Abgabe sollte ein Zeitraum mit einer unabhängigen Berechnung verglichen werden.

## 11. Quellen

- [Anlage EÜR 2026 mit Anleitung, BMF-Schreiben vom 01.09.2026](https://www.bundesfinanzministerium.de/Content/DE/Downloads/BMF_Schreiben/Steuerarten/Einkommensteuer/2026-09-01-anlage-EUER-2026.html)
- [Umsatzsteuer-Voranmeldung 2027, BMF-Schreiben vom 18.12.2026](https://www.bundesfinanzministerium.de/Content/DE/Downloads/BMF_Schreiben/Steuerarten/Umsatzsteuer/2026-12-22-vordruckmuster-USt-voranmeldung-2027.html)
- [Umsatzsteuererklärung 2027, BMF (PDF)](https://www.bundesfinanzministerium.de/Content/DE/Downloads/BMF_Schreiben/Steuerarten/Umsatzsteuer/2026-12-21-muster-USt-erklaerung-2027.pdf?__blob=publicationFile&v=7)
- [Steuerliche Änderungen zum Jahreswechsel, IHK Pfalz](https://www.ihk.de/pfalz/innovation-umwelt-und-existenzgruendung/steuern-und-oeffentliche-finanzen/steuerliche-aenderungen-jahreswechsel-5402242)
- [ELSTER für Entwickler](https://www.elster.de/eportal/infoseite/entwickler)
