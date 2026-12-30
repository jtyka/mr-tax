import { useMutation, useQueryClient } from "@tanstack/react-query"
import { createFileRoute, Link, Outlet, redirect, useNavigate } from "@tanstack/react-router"
import { LogOut } from "lucide-react"
import { Button } from "@/components/ui/button"
import { abmelden, NichtAngemeldet, statusAbfrage } from "@/lib/api"

export const Route = createFileRoute("/_intern")({
  beforeLoad: async ({ context, location }) => {
    try {
      await context.queryClient.ensureQueryData(statusAbfrage)
    } catch (fehler) {
      if (fehler instanceof NichtAngemeldet) {
        throw redirect({ to: "/anmelden", search: { ziel: location.href } })
      }
      throw fehler
    }
  },
  component: Rahmen,
})

function Rahmen() {
  const queryClient = useQueryClient()
  const navigate = useNavigate()
  const abmeldung = useMutation({
    mutationFn: abmelden,
    onSuccess: async () => {
      queryClient.clear()
      await navigate({ to: "/anmelden" })
    },
  })
  return (
    <div className="min-h-screen">
      <header className="border-b">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-6 py-3">
          <Link to="/" className="font-semibold">
            mr-tax
          </Link>
          <Button variant="ghost" size="sm" onClick={() => abmeldung.mutate()} disabled={abmeldung.isPending}>
            <LogOut /> Abmelden
          </Button>
        </div>
      </header>
      <main className="mx-auto max-w-5xl px-6 py-8">
        {abmeldung.error && (
          <p role="alert" className="mb-4 text-destructive">
            {abmeldung.error.message}
          </p>
        )}
        <Outlet />
      </main>
    </div>
  )
}
