package com.drivelink.connection;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

import com.drivelink.AbstractIntegrationTest;
import com.drivelink.crypto.TokenEncryptor;
import com.drivelink.user.User;
import com.drivelink.user.UserRepository;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Proves the row lock in {@link BoxConnectionRepository#findByUserIdForUpdate} serializes
 * concurrent refreshes: with N threads racing on an expired token, Box's refresh endpoint
 * (simulated here, since a real refresh token is single-use) must be called exactly once.
 */
class BoxConnectionServiceConcurrencyTest extends AbstractIntegrationTest {

    private static WireMockServer boxServer;

    @DynamicPropertySource
    static void boxTokenUrl(DynamicPropertyRegistry registry) {
        boxServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        boxServer.start();
        registry.add("box.token-url", () -> boxServer.baseUrl() + "/oauth2/token");
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BoxConnectionRepository connectionRepository;

    @Autowired
    private BoxConnectionService connectionService;

    @Autowired
    private TokenEncryptor tokenEncryptor;

    @BeforeEach
    void resetStubs() {
        boxServer.resetAll();
    }

    @AfterEach
    void stopServer() {
        boxServer.stop();
    }

    @Test
    void concurrentRefreshesCallBoxExactlyOnce() throws InterruptedException {
        AtomicInteger refreshCalls = new AtomicInteger();
        boxServer.stubFor(post(urlEqualTo("/oauth2/token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                                """
                                {"access_token":"new-access","refresh_token":"new-refresh","expires_in":3600,"token_type":"bearer"}
                                """)));

        User user = userRepository.save(new User("concurrent@example.com", "hash"));
        connectionRepository.save(new BoxConnection(
                user.getId(),
                "box-user-1",
                tokenEncryptor.encrypt("old-access"),
                tokenEncryptor.encrypt("old-refresh"),
                Instant.now().minusSeconds(60)));

        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    connectionService.getValidAccessToken(user.getId());
                    refreshCalls.incrementAndGet();
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        done.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(refreshCalls.get()).isEqualTo(threadCount);
        boxServer.verify(1, postRequestedFor(urlEqualTo("/oauth2/token")));
    }
}
