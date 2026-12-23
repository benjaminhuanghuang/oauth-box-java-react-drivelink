import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { type ChangeEvent, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { downloadUrl, listFiles, uploadFile } from '@/api/files'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { ApiError } from '@/api/client'

export function FilesPage() {
  const [folderId, setFolderId] = useState('0')
  const fileInputRef = useRef<HTMLInputElement>(null)
  const queryClient = useQueryClient()

  const filesQuery = useQuery({
    queryKey: ['files', folderId],
    queryFn: () => listFiles(folderId),
  })

  const uploadMutation = useMutation({
    mutationFn: (file: File) => uploadFile(folderId, file),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['files', folderId] }),
  })

  const reconnectRequired =
    filesQuery.error instanceof ApiError && filesQuery.error.code === 'BOX_RECONNECT_REQUIRED'

  function handleFileChange(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0]
    if (file) {
      uploadMutation.mutate(file)
    }
    event.target.value = ''
  }

  if (reconnectRequired) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Reconnect your Box account</CardTitle>
        </CardHeader>
        <CardContent>
          <p className="mb-4 text-sm text-muted-foreground">
            Your Box access was revoked. Reconnect to keep browsing your files.
          </p>
          <Button asChild>
            <Link to="/connections">Go to Connection</Link>
          </Button>
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <CardTitle>Files</CardTitle>
        <div>
          <input
            ref={fileInputRef}
            type="file"
            className="hidden"
            onChange={handleFileChange}
          />
          <Button
            size="sm"
            disabled={uploadMutation.isPending}
            onClick={() => fileInputRef.current?.click()}
          >
            Upload
          </Button>
        </div>
      </CardHeader>
      <CardContent>
        {folderId !== '0' && (
          <Button variant="link" className="mb-2 px-0" onClick={() => setFolderId('0')}>
            Back to root
          </Button>
        )}
        <Table>
          <TableHeader>
            <TableRow>
              <TableHead>Name</TableHead>
              <TableHead>Size</TableHead>
              <TableHead />
            </TableRow>
          </TableHeader>
          <TableBody>
            {filesQuery.data?.entries.map((item) => (
              <TableRow key={item.id}>
                <TableCell>
                  {item.type === 'folder' ? (
                    <button
                      type="button"
                      className="underline"
                      onClick={() => setFolderId(item.id)}
                    >
                      {item.name}
                    </button>
                  ) : (
                    item.name
                  )}
                </TableCell>
                <TableCell>{item.size ?? '-'}</TableCell>
                <TableCell>
                  {item.type === 'file' && (
                    <a href={downloadUrl(item.id)} className="text-sm underline">
                      Download
                    </a>
                  )}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </CardContent>
    </Card>
  )
}
