# File list, upload, download

## Backend

### File list

GET /api/files?folderId=xxx → FilesController.java:39-44 → BoxApiClient.listFolderItems → GET /folders/{folderId}/items。

### Download

GET /api/files/{fileId}/content → FilesController.java:46-55 → BoxApiClient.downloadFile → GET /files/{fileId}/content，return ByteArrayResource setup Content-Disposition: attachment。

### Upload

POST /api/files（multipart）→ FilesController.java:57-65 → BoxApiClient.uploadFile →  Box upload.box.com/api/2.0/files/content，multipart body（attributes JSON + file field）
