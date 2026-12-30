# Kundentermin: Fahrt und Verpflegungspauschale

**Stand:** spezifiziert, wartet auf deine Freigabe. EÜR-Zeilen 72 (Fahrt) und 65 (Verpflegung).

## Eingabe

Datum, Kunde, Ort, Anlass, gefahrene Kilometer (hin und zurück), Abfahrt, Rückkehr. Wiederkehrende Termine lassen sich kopieren.

## Regeln

1. Fahrt mit privatem Pkw: 0,30 € je gefahrenem Kilometer.
2. Verpflegung: **14 €** bei **mehr als** 8 Stunden Abwesenheit. Genau 8 Stunden reichen nicht. Die früheren 12 € galten bis 2019.
3. Es zählt die Zeit von der Abfahrt zu Hause bis zur Rückkehr, nicht nur die Zeit beim Kunden.
4. 28 € gelten bei 24 Stunden, 14 € für An- und Abreisetag mit Übernachtung.
5. Die Dreimonatsfrist für lange Einsätze am selben Ort wird nicht gebaut. Sie spielt bei einzelnen Kundentagen keine Rolle.
6. Pauschalen enthalten keine Vorsteuer. Es fließt kein Geld vom Geschäftskonto.

## Beispiel

84 km gesamt, Abfahrt 07:30, Rückkehr 17:45, also 10 Stunden 15 Minuten.

| Ziel | Betrag |
|---|---:|
| Zeile 72: 84 × 0,30 € | 25,20 |
| Zeile 65 | 14,00 |
| Summe | 39,20 |

## Fertig, wenn

- das Beispiel genau diese Beträge ergibt,
- 8:00 Stunden 0 € und 8:01 Stunden 14 € ergeben,
- eine Jahresliste als Fahrtennachweis exportierbar ist.
