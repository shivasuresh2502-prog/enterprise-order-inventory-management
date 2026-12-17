package com.miso.eoims.order_service.security;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JwtCustomerIdentityResolver
        implements CustomerIdentityResolver {

    @Override
    public UUID resolveCustomerId(
            JwtAuthenticationToken authentication
    ) {

        String userId = authentication.getToken()
                .getClaimAsString("userId");

        if (userId == null || userId.isBlank()) {
            throw new IllegalStateException(
                    "Customer ID claim is missing from JWT"
            );
        }

        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "Invalid customer ID in JWT",
                    exception
            );
        }
    }
}