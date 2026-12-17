package com.miso.eoims.order_service.integration.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ServiceTokenResponse(

        @JsonProperty("accessToken")
        String accessToken,

        @JsonProperty("tokenType")
        String tokenType,

        @JsonProperty("expiresIn")
        long expiresIn
) {
}