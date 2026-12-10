package com.miso.eoims.auth_service.service;

import com.miso.eoims.auth_service.dto.request.RegisterRequest;
import com.miso.eoims.auth_service.dto.request.LoginRequest;
import com.miso.eoims.auth_service.dto.response.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    AuthResult login(LoginRequest request);

    AuthResult refresh(String refreshToken);

    void logout(String refreshToken);
}