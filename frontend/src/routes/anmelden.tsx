import { useMutation } from "@tanstack/react-query"
import { createFileRoute, useRouter } from "@tanstack/react-router"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { anmelden } from "@/lib/api"

export const Route = createFileRoute("/anmelden")({
  // Nur Ziele innerhalb der Anwendung, damit niemand über den Link woandershin geleitet wird.
  validateSearch: (suche: Record<string, unknown>): { ziel?: string } =>
    typeof suche.ziel === "string" && /^\/(?![/\\])/.test(suche.ziel) ? { ziel: suche.ziel } : { ziel: undefined },
  component: Anmelden,
})

function Anmelden() {
  const { ziel } = Route.useSearch()
  const router = useRouter()
  const anmeldung = useMutation({
    mutationFn: (daten: FormData) => anmelden(String(daten.get("benutzer")), String(daten.get("passwort"))),
    onSuccess: () => router.history.push(ziel ?? "/"),
  })
  return (
    <main className="flex min-h-screen items-center justify-center p-6">
      <Card className="w-full max-w-sm">
        <CardHeader>
          <CardTitle>
            <h1>mr-tax</h1>
          </CardTitle>
        </CardHeader>
        <CardContent>
          <form
            className="grid gap-4"
            onSubmit={(ereignis) => {
              ereignis.preventDefault()
              anmeldung.mutate(new FormData(ereignis.currentTarget))
            }}
          >
            <div className="grid gap-2">
              <Label htmlFor="benutzer">Benutzername</Label>
              <Input id="benutzer" name="benutzer" autoComplete="username" required autoFocus />
            </div>
            <div className="grid gap-2">
              <Label htmlFor="passwort">Passwort</Label>
              <Input id="passwort" name="passwort" type="password" autoComplete="current-password" required />
            </div>
            {anmeldung.error && (
              <p role="alert" className="text-sm text-destructive">
                {anmeldung.error.message}
              </p>
            )}
            <Button type="submit" disabled={anmeldung.isPending}>
              Anmelden
            </Button>
          </form>
        </CardContent>
      </Card>
    </main>
  )
}
