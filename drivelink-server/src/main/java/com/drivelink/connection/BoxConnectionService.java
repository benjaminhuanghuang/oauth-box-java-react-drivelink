package com.drivelink.connection;

import com.drivelink.box.BoxApiException;
import com.drivelink.box.BoxOAuthClient;
import com.drivelink.box.BoxTokenResponse;
import com.drivelink.crypto.TokenEncryptor;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BoxConnectionService {

    private static final java.time.Duration REFRESH_SKEW = java.time.Duration.ofMinutes(2);

    private final BoxConnectionRepository connectionRepository;
    private final BoxOAuthClient boxOAuthClient;
    private final TokenEncryptor tokenEncryptor;

    public BoxConnectionService(
            BoxConnectionRepository connectionRepository,
            BoxOAuthClient boxOAuthClient,
            TokenEncryptor tokenEncryptor) {
        this.connectionRepository = connectionRepository;
        this.boxOAuthClient = boxOAuthClient;
        this.tokenEncryptor = tokenEncryptor;
    }

    @Transactional
    public BoxConnection createConnection(UUID userId, String boxUserId, BoxTokenResponse tokens) {
        BoxConnection connection = new BoxConnection(
                userId,
                boxUserId,
                tokenEncryptor.encrypt(tokens.accessToken()),
                tokenEncryptor.encrypt(tokens.refreshToken()),
                Instant.now().plusSeconds(tokens.expiresInSeconds()));
        return connectionRepository.save(connection);
    }

    /**
     * Returns a usable Box access token for the user, refreshing it first if it is expired or
     * close to expiring. Takes a row lock on the connection so concurrent requests from the same
     * user cannot both refresh and overwrite each other's new tokens.
     */
    @Transactional
    public String getValidAccessToken(UUID userId) {
        BoxConnection connection = connectionRepository
                .findByUserIdForUpdate(userId)
                .orElseThrow(() -> new NoSuchElementException("No Box connection for user " + userId));

        if (connection.getStatus() == BoxConnection.Status.REVOKED) {
            throw new BoxConnectionRevokedException(userId);
        }

        if (Instant.now().isBefore(connection.getAccessTokenExpiresAt().minus(REFRESH_SKEW))) {
            return tokenEncryptor.decrypt(connection.getEncryptedAccessToken());
        }

        String refreshToken = tokenEncryptor.decrypt(connection.getEncryptedRefreshToken());
        try {
            BoxTokenResponse refreshed = boxOAuthClient.refreshTokens(refreshToken);
            connection.rotateTokens(
                    tokenEncryptor.encrypt(refreshed.accessToken()),
                    tokenEncryptor.encrypt(refreshed.refreshToken()),
                    Instant.now().plusSeconds(refreshed.expiresInSeconds()));
            return refreshed.accessToken();
        } catch (BoxApiException e) {
            if (e.isInvalidGrant()) {
                connection.revoke();
                throw new BoxConnectionRevokedException(userId);
            }
            throw e;
        }
    }
}
