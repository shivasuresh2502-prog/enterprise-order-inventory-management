package com.miso.eoims.auth_service.service;

import com.miso.eoims.auth_service.dto.request.ServiceTokenRequest;
import com.miso.eoims.auth_service.dto.response.ServiceTokenResponse;
import com.miso.eoims.auth_service.security.JwtTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class ServiceTokenService {

    private final String configuredClientId;
    private final String configuredClientSecret;
    private final long expirationSeconds;
    private final JwtTokenService jwtTokenService;

    public ServiceTokenService(
            @Value("${security.service-client.client-id}") String configuredClientId,
            @Value("${security.service-client.client-secret}") String configuredClientSecret,
            @Value("${security.service-client.token-expiration:300}") long expirationSeconds,
            JwtTokenService jwtTokenService) {
        this.configuredClientId = configuredClientId;
        this.configuredClientSecret = configuredClientSecret;
        this.expirationSeconds = expirationSeconds;
        this.jwtTokenService = jwtTokenService;
    }

    public ServiceTokenResponse issue(ServiceTokenRequest request) {
        boolean validClient = MessageDigest.isEqual(
                configuredClientId.getBytes(StandardCharsets.UTF_8),
                request.clientId().getBytes(StandardCharsets.UTF_8));
        boolean validSecret = MessageDigest.isEqual(
                configuredClientSecret.getBytes(StandardCharsets.UTF_8),
                request.clientSecret().getBytes(StandardCharsets.UTF_8));

        if (!validClient || !validSecret) {
            throw new org.springframework.security.authentication.BadCredentialsException(
                    "Invalid service client credentials");
        }

        String token = jwtTokenService.generateServiceToken(
                configuredClientId, expirationSeconds);

        return new ServiceTokenResponse(
                token, "Bearer", expirationSeconds, configuredClientId);
    }
}
