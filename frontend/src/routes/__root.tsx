import type { QueryClient } from "@tanstack/react-query"
import { createRootRouteWithContext, Link, Outlet } from "@tanstack/react-router"

export const Route = createRootRouteWithContext<{ queryClient: QueryClient }>()({
  component: Outlet,
  notFoundComponent: () => (
    <main className="mx-auto max-w-xl p-8">
      <h1 className="text-xl font-semibold">Diese Seite gibt es nicht.</h1>
      <Link to="/" className="mt-4 inline-block underline">
        Zur Übersicht
      </Link>
    </main>
  ),
  errorComponent: ({ error }) => (
    <main className="mx-auto max-w-xl p-8">
      <h1 className="text-xl font-semibold">mr-tax ist gerade nicht erreichbar.</h1>
      <p className="mt-2 text-muted-foreground">{error instanceof Error ? error.message : "Unbekannter Fehler"}</p>
    </main>
  ),
})
