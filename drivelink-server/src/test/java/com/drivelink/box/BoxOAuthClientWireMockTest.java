package com.drivelink.box;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class BoxOAuthClientWireMockTest {

    private WireMockServer boxServer;
    private BoxOAuthClient client;

    @BeforeEach
    void startServer() {
        boxServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        boxServer.start();
        BoxProperties properties = new BoxProperties(
                "client-id",
                "client-secret",
                "http://localhost/callback",
                "http://localhost/authorize",
                boxServer.baseUrl() + "/oauth2/token",
                boxServer.baseUrl());
        client = new BoxOAuthClient(RestClient.builder(), properties);
    }

    @AfterEach
    void stopServer() {
        boxServer.stop();
    }

    @Test
    void refreshTokensReturnsNewTokens() {
        boxServer.stubFor(post(urlEqualTo("/oauth2/token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                                """
                                {"access_token":"new-access","refresh_token":"new-refresh","expires_in":3600,"token_type":"bearer"}
                                """)));

        BoxTokenResponse response = client.refreshTokens("old-refresh-token");

        assertThat(response.accessToken()).isEqualTo("new-access");
        assertThat(response.refreshToken()).isEqualTo("new-refresh");
        assertThat(response.expiresInSeconds()).isEqualTo(3600);
    }

    @Test
    void refreshTokensWithRevokedGrantThrowsInvalidGrant() {
        boxServer.stubFor(post(urlEqualTo("/oauth2/token"))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                                """
                                {"error":"invalid_grant","error_description":"Refresh token has expired or been revoked"}
                                """)));

        assertThatThrownBy(() -> client.refreshTokens("revoked-refresh-token"))
                .isInstanceOf(BoxApiException.class)
                .matches(e -> ((BoxApiException) e).isInvalidGrant());
    }
}
