package com.miso.eoims.auth_service.exception;

public class RefreshTokenReuseException extends RuntimeException {

    public RefreshTokenReuseException() {
        super("Refresh token reuse detected. Please log in again.");
    }
}