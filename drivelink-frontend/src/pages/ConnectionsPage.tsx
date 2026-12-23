import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useSearchParams } from 'react-router-dom'
import { disconnect, getAuthorizeUrl, getConnectionStatus } from '@/api/connections'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'

export function ConnectionsPage() {
  const [searchParams] = useSearchParams()
  const queryClient = useQueryClient()

  const statusQuery = useQuery({
    queryKey: ['connectionStatus'],
    queryFn: getConnectionStatus,
  })

  const connectMutation = useMutation({
    mutationFn: getAuthorizeUrl,
    onSuccess: (data) => {
      window.location.href = data.url
    },
  })

  const disconnectMutation = useMutation({
    mutationFn: disconnect,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['connectionStatus'] }),
  })

  const connectError = searchParams.get('error')
  const status = statusQuery.data?.status ?? 'NOT_CONNECTED'

  return (
    <div className="flex flex-col gap-4">
      <Card>
        <CardHeader>
          <CardTitle>Box connection</CardTitle>
        </CardHeader>
        <CardContent className="flex flex-col gap-4">
          {connectError && (
            <p className="text-sm text-destructive">
              Connecting to Box failed. Please try again.
            </p>
          )}

          {status === 'NOT_CONNECTED' && (
            <>
              <p className="text-sm text-muted-foreground">
                Connect your Box account to browse, upload, and download files.
              </p>
              <Button
                onClick={() => connectMutation.mutate()}
                disabled={connectMutation.isPending}
                className="w-fit"
              >
                Connect Box account
              </Button>
            </>
          )}

          {status === 'ACTIVE' && (
            <>
              <p className="text-sm">
                Connected as Box user <span className="font-medium">{statusQuery.data?.boxUserId}</span>.
              </p>
              <Button
                variant="outline"
                onClick={() => disconnectMutation.mutate()}
                disabled={disconnectMutation.isPending}
                className="w-fit"
              >
                Disconnect
              </Button>
            </>
          )}

          {status === 'REVOKED' && (
            <>
              <p className="text-sm text-destructive">
                Box access was revoked. Reconnect to keep browsing your files.
              </p>
              <Button
                onClick={() => connectMutation.mutate()}
                disabled={connectMutation.isPending}
                className="w-fit"
              >
                Reconnect Box account
              </Button>
            </>
          )}
        </CardContent>
      </Card>
    </div>
  )
}
