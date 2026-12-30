import { useSuspenseQuery } from "@tanstack/react-query"
import { createFileRoute } from "@tanstack/react-router"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { statusAbfrage } from "@/lib/api"

export const Route = createFileRoute("/_intern/")({ component: Uebersicht })

function Uebersicht() {
  const { data: status } = useSuspenseQuery(statusAbfrage)
  return (
    <Card className="max-w-md">
      <CardHeader>
        <CardTitle>
          <h1>Das Grundgerüst läuft</h1>
        </CardTitle>
        <CardDescription>Buchungen und Formulare folgen als Nächstes.</CardDescription>
      </CardHeader>
      <CardContent>
        <dl className="grid grid-cols-[auto_1fr] gap-x-6 gap-y-2 text-sm">
          <dt className="text-muted-foreground">Angemeldet als</dt>
          <dd>{status.benutzer}</dd>
          <dt className="text-muted-foreground">Version</dt>
          <dd>{status.version}</dd>
          <dt className="text-muted-foreground">Datenbankschema</dt>
          <dd>{status.datenbankSchema}</dd>
        </dl>
      </CardContent>
    </Card>
  )
}
