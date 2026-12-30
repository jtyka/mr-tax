import { expect, test } from "vitest"
import { formatiereEuro } from "./geld"

const lesbar = (text: string) => text.replace(/\s/g, " ")

test("formatiert Beträge deutsch", () => {
  expect(lesbar(formatiereEuro("1217.65"))).toBe("1.217,65 €")
  expect(lesbar(formatiereEuro("-243.15"))).toBe("-243,15 €")
  expect(lesbar(formatiereEuro("0.10"))).toBe("0,10 €")
})

test("bleibt genau, wo Gleitkommazahlen Cents verlieren", () => {
  expect(lesbar(formatiereEuro("90071992547409.93"))).toBe("90.071.992.547.409,93 €")
})

test("lehnt andere Formate ab", () => {
  expect(() => formatiereEuro("1.217,65")).toThrow()
  expect(() => formatiereEuro("")).toThrow()
})
