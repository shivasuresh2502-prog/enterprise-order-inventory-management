package com.miso.eoims.order_service.integration.auth;

public record ServiceTokenRequest(
        String clientId,
        String clientSecret
) {
}