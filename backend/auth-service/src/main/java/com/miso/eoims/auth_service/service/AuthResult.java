package com.miso.eoims.auth_service.service;

import com.miso.eoims.auth_service.dto.response.LoginResponse;

public record AuthResult(
        LoginResponse response,
        String refreshToken
) {}