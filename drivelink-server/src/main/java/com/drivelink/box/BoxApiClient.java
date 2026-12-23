package com.drivelink.box;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Calls the Box content API directly via RestClient, authenticating each request with the
 * caller-supplied access token so this client stays stateless.
 */
@Component
public class BoxApiClient {

    private final RestClient restClient;
    private final BoxProperties properties;

    public BoxApiClient(RestClient.Builder restClientBuilder, BoxProperties properties) {
        this.restClient = restClientBuilder.build();
        this.properties = properties;
    }

    public BoxUserInfo getCurrentUser(String accessToken) {
        return restClient
                .get()
                .uri(properties.apiBaseUrl() + "/users/me")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(BoxUserInfo.class);
    }

    public BoxFolderListing listFolderItems(String accessToken, String folderId) {
        return restClient
                .get()
                .uri(properties.apiBaseUrl() + "/folders/{folderId}/items", folderId)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(BoxFolderListing.class);
    }

    public byte[] downloadFile(String accessToken, String fileId) {
        return restClient
                .get()
                .uri(properties.apiBaseUrl() + "/files/{fileId}/content", fileId)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(byte[].class);
    }

    public BoxFileItem uploadFile(String accessToken, String parentFolderId, String fileName, byte[] content) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("attributes", "{\"name\":\"" + fileName + "\",\"parent\":{\"id\":\"" + parentFolderId + "\"}}");

        ByteArrayResource fileResource = new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return fileName;
            }
        };
        body.add("file", fileResource);

        BoxFolderListing response = restClient
                .post()
                .uri("https://upload.box.com/api/2.0/files/content")
                .headers(headers -> {
                    headers.setBearerAuth(accessToken);
                    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
                })
                .body(body)
                .retrieve()
                .body(BoxFolderListing.class);

        return response == null || response.entries().isEmpty() ? null : response.entries().get(0);
    }
}
