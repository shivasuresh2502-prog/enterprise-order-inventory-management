package com.miso.eoims.order_service.integration.auth;

import com.miso.eoims.order_service.integration.exception.ExternalServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;

@Component
public class AuthServiceClient {

    private final RestClient restClient;

    private final String clientId;
    private final String clientSecret;

    private String cachedToken;
    private Instant tokenExpiry;

    public AuthServiceClient(
            RestClient.Builder builder,

            @Value("${services.auth.base-url}")
            String authBaseUrl,

            @Value("${services.auth.client-id}")
            String clientId,

            @Value("${services.auth.client-secret}")
            String clientSecret
    ) {
        this.restClient = builder
                .baseUrl(authBaseUrl)
                .build();

        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public synchronized String getAccessToken() {

        if (cachedToken != null &&
                tokenExpiry != null &&
                Instant.now().isBefore(tokenExpiry)) {

            return cachedToken;
        }

        try {

            ServiceTokenRequest request =
                    new ServiceTokenRequest(clientId, clientSecret);

            ServiceTokenResponse response = restClient
                    .post()
                    .uri("/api/auth/service-token")
                    .body(request)
                    .retrieve()
                    .body(ServiceTokenResponse.class);

            if (response == null ||
                    response.accessToken() == null ||
                    response.accessToken().isBlank()) {

                throw new ExternalServiceException(
                        "Auth Service returned an invalid service token"
                );
            }

            cachedToken = response.accessToken();

            long safeExpiry = Math.max(1, response.expiresIn() - 30);

            tokenExpiry = Instant.now().plusSeconds(safeExpiry);

            return cachedToken;

        } catch (RestClientException exception) {

            throw new ExternalServiceException(
                    "Unable to obtain service token from Auth Service",
                    exception
            );
        }
    }
}