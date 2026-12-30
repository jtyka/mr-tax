# Belege automatisch auslesen

**Stand:** spezifiziert, wartet auf deine Freigabe

## Was ich möchte

Ich lade eine Rechnung hoch oder fotografiere sie. mr-tax füllt die Buchung aus, ich prüfe und bestätige.

## Ablauf

1. **E-Rechnung (XML):** Werte direkt übernehmen, ohne Texterkennung.
2. **PDF mit Text:** Text direkt auslesen.
3. **Foto oder Scan:** Texterkennung (OCR).
4. mr-tax schlägt Lieferant, Datum, Rechnungsnummer, Netto und Umsatzsteuer je Steuersatz, Brutto, Kategorie und Steuerfall vor.
5. Nicht sicher erkannte Felder bleiben leer. Ohne deine Bestätigung wird nichts gebucht.

## Prüfungen

- Netto + Umsatzsteuer = Brutto, für jeden Steuersatz einzeln
- Rechnungsnummer und Lieferant noch nicht vorhanden
- Passender Bankumsatz gefunden
- Bei Bewirtung fragt mr-tax Teilnehmer, Anlass und Trinkgeld ab, wenn sie fehlen

## Entscheidung

Belege werden nur lokal ausgelesen und nie an Claude oder einen anderen Dienst geschickt. Was die lokale Texterkennung nicht sicher erkennt, bleibt leer und wird von Hand eingetippt.

## Fertig, wenn

- je ein Beispiel für XML, PDF und Foto richtig vorgeschlagen wird,
- ein Bon mit 7 % und 19 % in zwei Beträge aufgeteilt wird.
