package com.miso.eoims.order_service.security;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.UUID;

public interface CustomerIdentityResolver {

    UUID resolveCustomerId(JwtAuthenticationToken authentication);
}