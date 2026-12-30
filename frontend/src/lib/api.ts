import { queryOptions } from "@tanstack/react-query"
import createClient from "openapi-fetch"
import type { paths } from "./api-typen"

export class NichtAngemeldet extends Error {}

function csrfHeader(): Record<string, string> {
  const token = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/)?.[1]
  return token ? { "X-XSRF-TOKEN": decodeURIComponent(token) } : {}
}

export const api = createClient<paths>({ baseUrl: "/" })

api.use({
  onRequest({ request }) {
    if (request.method !== "GET") {
      for (const [name, wert] of Object.entries(csrfHeader())) request.headers.set(name, wert)
    }
    return request
  },
  onResponse({ response }) {
    if (response.status === 401) throw new NichtAngemeldet()
    if (!response.ok) throw new Error(`Der Server meldet Fehler ${response.status}.`)
  },
})

export const statusAbfrage = queryOptions({
  queryKey: ["status"],
  queryFn: async () => (await api.GET("/api/status")).data!,
})

export async function anmelden(benutzer: string, passwort: string) {
  // Beim Abmelden löscht der Server das CSRF-Cookie. Jede Anfrage an die API setzt es neu.
  if (!csrfHeader()["X-XSRF-TOKEN"]) await fetch("/api/status")
  const antwort = await fetch("/api/login", {
    method: "POST",
    headers: csrfHeader(),
    body: new URLSearchParams({ username: benutzer, password: passwort }),
  })
  if (antwort.status === 401) throw new Error("Benutzername oder Passwort ist falsch.")
  if (!antwort.ok) throw new Error(`Anmeldung nicht möglich (Fehler ${antwort.status}). Bitte lade die Seite neu.`)
}

export async function abmelden() {
  const antwort = await fetch("/api/logout", { method: "POST", headers: csrfHeader() })
  if (!antwort.ok) throw new Error(`Abmelden nicht möglich (Fehler ${antwort.status}).`)
}
