import { api } from './client'

export interface BoxFileItem {
  id: string
  type: string
  name: string
  size: number | null
}

export interface BoxFolderListing {
  totalCount: number
  entries: BoxFileItem[]
}

export function listFiles(folderId = '0') {
  return api.get<BoxFolderListing>(`/files?folderId=${encodeURIComponent(folderId)}`)
}

export function downloadUrl(fileId: string) {
  return `/api/files/${fileId}/content`
}

export async function uploadFile(folderId: string, file: File) {
  const formData = new FormData()
  formData.append('folderId', folderId)
  formData.append('file', file)

  const response = await fetch('/api/files', {
    method: 'POST',
    credentials: 'include',
    body: formData,
  })
  if (!response.ok) {
    throw new Error(`Upload failed: ${response.statusText}`)
  }
  return response.json() as Promise<BoxFileItem>
}
