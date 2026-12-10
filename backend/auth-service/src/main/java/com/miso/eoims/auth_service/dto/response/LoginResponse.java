package com.miso.eoims.auth_service.dto.response;

import java.util.List;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String email,
        List<String> roles
) {}