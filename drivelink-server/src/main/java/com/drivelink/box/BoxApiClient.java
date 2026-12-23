package com.drivelink.box;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    private final ObjectMapper objectMapper;

    public BoxApiClient(RestClient.Builder restClientBuilder, BoxProperties properties, ObjectMapper objectMapper) {
        this.restClient = restClientBuilder.build();
        this.properties = properties;
        this.objectMapper = objectMapper;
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

    public BoxFileItem uploadFile(String accessToken, String parentFolderId, String fileName, byte[] content)
            throws JsonProcessingException {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        String attributes =
                objectMapper.writeValueAsString(new UploadAttributes(fileName, new UploadAttributes.Parent(parentFolderId)));
        body.add("attributes", attributes);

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

    private record UploadAttributes(String name, Parent parent) {
        private record Parent(String id) {
        }
    }
}
