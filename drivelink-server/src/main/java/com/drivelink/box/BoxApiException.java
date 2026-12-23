package com.drivelink.box;

public class BoxApiException extends RuntimeException {

    private final boolean invalidGrant;

    public BoxApiException(String message, boolean invalidGrant, Throwable cause) {
        super(message, cause);
        this.invalidGrant = invalidGrant;
    }

    public boolean isInvalidGrant() {
        return invalidGrant;
    }
}
