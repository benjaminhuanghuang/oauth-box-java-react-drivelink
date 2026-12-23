package com.drivelink.connection;

import java.util.UUID;

/** Thrown when a user's Box connection is revoked and they need to reconnect. */
public class BoxConnectionRevokedException extends RuntimeException {

    public BoxConnectionRevokedException(UUID userId) {
        super("Box connection revoked for user " + userId);
    }
}
