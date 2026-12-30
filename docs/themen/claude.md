# Claude-Abo und API-Kosten

**Stand:** spezifiziert, wartet auf deine Freigabe. EÜR-Zeile 51 (Vorschlag).

## Ausgangslage

Aussteller in Irland, Rechnung auf die Firma mit USt-IdNr., 18 € im Monat. Auf der Rechnung steht „Reverse Charge applies“, also gilt § 13b.

## Regeln

1. Steht auf der Rechnung **keine** Umsatzsteuer (0 % oder „Reverse Charge“), schuldest du sie selbst (§ 13b UStG).
2. Du meldest die Steuer an und ziehst sie in derselben Voranmeldung als Vorsteuer wieder ab. Unterm Strich zahlst du nichts.
3. In der EÜR steht nur der Rechnungsbetrag. Die Steuer nach § 13b erscheint dort nicht.
4. Steht doch Umsatzsteuer auf der Rechnung, bucht mr-tax sie nicht automatisch als Vorsteuer, sondern fragt nach.

## Beispiel für einen Monat

| Ziel | Betrag |
|---|---:|
| Voranmeldung Kennzahl 46, Betrag | 18 |
| Voranmeldung Kennzahl 47, Steuer 19 % | 3,42 |
| Voranmeldung Kennzahl 67, Vorsteuer | 3,42 |
| Auswirkung auf die Zahlung | 0,00 |
| EÜR Zeile 51 | 18,00 |

## Fertig, wenn

- das Beispiel genau diese Beträge ergibt,
- der Lieferant „Claude“ den Steuerfall beim Import automatisch vorschlägt.
