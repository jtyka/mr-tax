# Privatentnahmen und Privateinlagen

**Stand:** freigegeben am 30.12.2026. EÜR-Zeilen 107 (Entnahmen, Kennzahl 122) und 108 (Einlagen, Kennzahl 123).

## Was ich möchte

Nach dem CSV-Import hake ich bei jedem Bankumsatz an, ob er privat ist. mr-tax bildet daraus die beiden Summen für ELSTER.

## Ansicht

| Datum | Text | Betrag | Privatentnahme | Privateinlage | Betrieblich |
|---|---|---:|:---:|:---:|---|
| 02.03.2026 | Überweisung auf Privatkonto | −3.000,00 | ☑ | ☐ | |
| 10.03.2026 | Finanzamt, Einkommensteuer | −1.200,00 | ☑ | ☐ | |
| 11.03.2026 | Übertrag vom Privatkonto | +500,00 | ☐ | ☑ | |
| 15.03.2026 | Kunde X, Rechnung 12 | +5.950,00 | ☐ | ☐ | Einnahme 19 % |

## Regeln

1. Es kann höchstens ein Haken gesetzt sein. Ein Umsatz ist entweder privat oder betrieblich.
2. Geld raus und privat ist eine Entnahme, Geld rein und privat eine Einlage. mr-tax sperrt den unpassenden Haken.
3. mr-tax merkt sich Empfänger und schlägt den Haken beim nächsten Import vor. Mehrere Zeilen lassen sich gemeinsam anhaken.
4. Einkommensteuer, Krankenversicherung und private Vorsorge vom Geschäftskonto sind Entnahmen. Umsatzsteuer ist betrieblich.
5. Das Jahr lässt sich erst abschließen, wenn jeder Umsatz zugeordnet ist.

## Was nicht in der CSV steht

Diese Beträge ergänzt mr-tax selbst als Einlage, weil du sie privat getragen hast:

- Fahrten mit dem privaten Pkw (Zeile 72)
- Verpflegungspauschalen (Zeile 65)
- bar oder mit privater Karte bezahlte Betriebsausgaben
- anteilige Kosten des Arbeitszimmers, die vom Privatkonto abgehen

## Beispiel

| Einlagen | Betrag |
|---|---:|
| Übertrag vom Privatkonto | 500,00 |
| Kundentermin, 84 km | 25,20 |
| Verpflegungspauschale | 14,00 |
| Fachbuch, privat bezahlt | 42,80 |
| **Zeile 108, Kennzahl 123** | **582,00** |

Entnahmen: 3.000,00 + 1.200,00 = **4.200,00** in Zeile 107, Kennzahl 122.

## Fertig, wenn

- beide Summen genau so entstehen und bis zum Bankumsatz aufklappbar sind,
- mr-tax warnt, wenn eine Zeile leer oder 0 ist, weil ELSTER das nach Nutzerberichten ablehnt.

## Grundlage

Anleitung zur Anlage EÜR 2026: Die Zeilen sind unabhängig von Schuldzinsen auszufüllen, auch Geldentnahmen und Geldeinlagen zählen. Regel 4 und die Liste der automatischen Einlagen sind meine fachliche Einordnung.
