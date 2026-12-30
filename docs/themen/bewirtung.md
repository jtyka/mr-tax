# Bewirtung

**Stand:** freigegeben am 30.12.2026. EÜR-Zeile 64.

## Was ich möchte

Ich trage einen Restaurantbeleg ein. mr-tax teilt ihn richtig auf und sagt mir, wenn eine Pflichtangabe fehlt.

## Eingabe

| Feld | Beispiel |
|---|---|
| Datum und Ort | 12.03.2027, Gasthaus Muster, Musterstadt |
| Teilnehmer, dich eingeschlossen | Name und Firma je Person |
| Anlass, möglichst konkret | „Abstimmung Migration Kundenportal“ statt „Geschäftsessen“ |
| Beträge je Steuersatz | 7 % und 19 % getrennt |
| Trinkgeld | eigenes Feld |
| Bezahlt mit | Geschäftskonto, bar oder privater Karte |
| Beleg | Foto oder PDF |

Teilnehmer und Anlass werden dauerhaft gespeichert, sind durchsuchbar und erscheinen auf einem druckbaren Bewirtungsbeleg.

## Regeln

1. 70 % des Nettobetrags sind abziehbar (Zeile 64, Kennzahl 175), 30 % nicht (Kennzahl 165).
2. Die Vorsteuer ist in voller Höhe abziehbar (EÜR Zeile 58, Umsatzsteuererklärung Kennzahl 320).
3. Trinkgeld zählt zu den Bewirtungskosten, enthält aber keine Vorsteuer. Steht es nicht auf der Rechnung, braucht es eine Bestätigung oder einen Eigenbeleg.
4. Fehlen Ort, Tag, Teilnehmer, Anlass oder Beleg, bleibt die Buchung ein Entwurf.
5. Beide Beträge werden in ELSTER eingetragen. Nur die 70 % mindern den Gewinn, die 30 % sind eine reine Angabe.

Regeln 1, 2 und die Pflichtangaben stammen aus der Anleitung zur Anlage EÜR 2026. Regel 3 und die Steuersätze (Speisen seit 2026 mit 7 %) stammen aus Fachbeiträgen, nicht aus dem BMF-Schreiben selbst.

Kennzahlen sind die amtlichen Feldnummern aus dem Vordruck, keine internen Werte von mr-tax.

## Beispiel

Speisen 60,00 € netto mit 7 % (4,20 €), Getränke 40,00 € netto mit 19 % (7,60 €), Trinkgeld 8,20 €, bezahlt 120,00 €.

| Ziel | Betrag |
|---|---:|
| Zeile 64, rechtes Feld „abziehbar“, Kennzahl 175 (70 % von 108,20) | 75,74 |
| Zeile 64, linkes Feld „nicht abziehbar“, Kennzahl 165 (30 % von 108,20) | 32,46 |
| Vorsteuer, Zeile 58 und Kennzahl 320 | 11,80 |
| Summe | 120,00 |

## Fertig, wenn

- das Beispiel genau diese Beträge ergibt,
- jeder Betrag bis zum Beleg aufklappbar ist,
- eine Buchung ohne Teilnehmer nicht abgeschlossen werden kann.
