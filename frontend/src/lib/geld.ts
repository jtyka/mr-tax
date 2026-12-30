const euro = new Intl.NumberFormat("de-DE", { style: "currency", currency: "EUR" })

/** Formatiert einen Betrag aus der API. Der String wird nie in eine Gleitkommazahl umgewandelt. */
export function formatiereEuro(betrag: string): string {
  if (!/^-?\d+(\.\d+)?$/.test(betrag)) throw new Error(`Kein gültiger Betrag: ${betrag}`)
  return euro.format(betrag as Intl.StringNumericLiteral)
}
