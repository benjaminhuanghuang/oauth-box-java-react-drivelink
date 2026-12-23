package com.drivelink.box;

import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Talks to Box's OAuth 2.0 token endpoint directly via RestClient, without the Box SDK.
 */
@Component
public class BoxOAuthClient {

    private final RestClient restClient;
    private final BoxProperties properties;

    public BoxOAuthClient(RestClient.Builder restClientBuilder, BoxProperties properties) {
        this.restClient = restClientBuilder.build();
        this.properties = properties;
    }

    public String authorizeUrl(String state) {
        return UriBuilder.of(properties.authorizeUrl())
                .queryParam("response_type", "code")
                .queryParam("client_id", properties.clientId())
                .queryParam("redirect_uri", properties.redirectUri())
                .queryParam("state", state)
                .build();
    }

    public BoxTokenResponse exchangeCodeForTokens(String code) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("code", code);
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        form.add("redirect_uri", properties.redirectUri());
        return postForm(form);
    }

    public BoxTokenResponse refreshTokens(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "refresh_token");
        form.add("refresh_token", refreshToken);
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        return postForm(form);
    }

    private BoxTokenResponse postForm(MultiValueMap<String, String> form) {
        try {
            return restClient
                    .post()
                    .uri(properties.tokenUrl())
                    .body(form)
                    .retrieve()
                    .body(BoxTokenResponse.class);
        } catch (RestClientResponseException e) {
            throw new BoxApiException("Box token request failed", isInvalidGrant(e), e);
        }
    }

    private boolean isInvalidGrant(RestClientResponseException e) {
        return e.getResponseBodyAsString().contains("invalid_grant");
    }

    /** Minimal query-string builder so this module has no extra dependency. */
    private static final class UriBuilder {
        private final StringBuilder sb;
        private boolean first = true;

        private UriBuilder(String base) {
            this.sb = new StringBuilder(base);
        }

        static UriBuilder of(String base) {
            return new UriBuilder(base);
        }

        UriBuilder queryParam(String name, String value) {
            sb.append(first ? '?' : '&');
            first = false;
            sb.append(name).append('=').append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
            return this;
        }

        String build() {
            return sb.toString();
        }
    }
}
