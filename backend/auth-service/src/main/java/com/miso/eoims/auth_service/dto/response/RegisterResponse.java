package com.miso.eoims.auth_service.dto.response;

import java.util.UUID;

public record RegisterResponse(
        UUID userId,
        String name,
        String email,
        String role,
        String message
) {}