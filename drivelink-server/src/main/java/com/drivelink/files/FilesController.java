package com.drivelink.files;

import com.drivelink.auth.CurrentUserResolver;
import com.drivelink.box.BoxApiClient;
import com.drivelink.box.BoxFileItem;
import com.drivelink.box.BoxFolderListing;
import com.drivelink.connection.BoxConnectionService;
import java.security.Principal;
import java.util.UUID;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FilesController {

    private final BoxConnectionService connectionService;
    private final BoxApiClient boxApiClient;
    private final CurrentUserResolver currentUserResolver;

    public FilesController(
            BoxConnectionService connectionService,
            BoxApiClient boxApiClient,
            CurrentUserResolver currentUserResolver) {
        this.connectionService = connectionService;
        this.boxApiClient = boxApiClient;
        this.currentUserResolver = currentUserResolver;
    }

    @GetMapping
    public BoxFolderListing list(
            @RequestParam(defaultValue = "0") String folderId, Principal principal) {
        String accessToken = connectionService.getValidAccessToken(userId(principal));
        return boxApiClient.listFolderItems(accessToken, folderId);
    }

    @GetMapping("/{fileId}/content")
    public ResponseEntity<ByteArrayResource> download(
            @PathVariable String fileId, Principal principal) {
        String accessToken = connectionService.getValidAccessToken(userId(principal));
        byte[] content = boxApiClient.downloadFile(accessToken, fileId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
                .body(new ByteArrayResource(content));
    }

    @PostMapping
    public BoxFileItem upload(
            @RequestParam String folderId,
            @RequestParam MultipartFile file,
            Principal principal)
            throws java.io.IOException {
        String accessToken = connectionService.getValidAccessToken(userId(principal));
        return boxApiClient.uploadFile(accessToken, folderId, file.getOriginalFilename(), file.getBytes());
    }

    private UUID userId(Principal principal) {
        return currentUserResolver.resolveId(principal);
    }
}
