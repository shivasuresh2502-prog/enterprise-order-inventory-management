package com.miso.eoims.auth_service.controller;

import com.miso.eoims.auth_service.dto.request.RegisterRequest;import com.miso.eoims.auth_service.dto.request.ServiceTokenRequest;import com.miso.eoims.auth_service.dto.response.ServiceTokenResponse;import com.miso.eoims.auth_service.service.ServiceTokenService;
import com.miso.eoims.auth_service.dto.response.RegisterResponse;
import com.miso.eoims.auth_service.service.AuthResult;
import com.miso.eoims.auth_service.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.miso.eoims.auth_service.dto.request.LoginRequest;
import com.miso.eoims.auth_service.dto.response.LoginResponse;

import java.util.Map;
import org.springframework.security.core.Authentication;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ResponseStatus;


import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final ServiceTokenService serviceTokenService;
    private final boolean secureCookie;
    private final long refreshTokenExpiration;

    public AuthController(
            AuthService authService,
            ServiceTokenService serviceTokenService,
            @Value("${security.cookie.secure:false}") boolean secureCookie,
            @Value("${security.jwt.refresh-token-expiration}") long refreshTokenExpiration) {

        this.authService = authService;
        this.serviceTokenService = serviceTokenService;
        this.secureCookie = secureCookie;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }


    @PostMapping("/service-token")
    public ServiceTokenResponse serviceToken(
            @Valid @RequestBody ServiceTokenRequest request) {
        return serviceTokenService.issue(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResult result = authService.login(request);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(result.refreshToken()).toString()
                )
                .body(result.response());
    }

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(
            Authentication authentication) {

        return Map.of(
                "email", authentication.getName(),
                "authorities", authentication.getAuthorities()
                        .stream()
                        .map(Object::toString)
                        .toList()
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(
                    value = "EOIMS_REFRESH_TOKEN",
                    required = false
            ) String refreshToken) {

        AuthResult result = authService.refresh(refreshToken);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        createRefreshCookie(result.refreshToken()).toString()
                )
                .body(result.response());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> logout(
            @CookieValue(
                    value = "EOIMS_REFRESH_TOKEN",
                    required = false
            ) String refreshToken) {

        authService.logout(refreshToken);

        return ResponseEntity.noContent()
                .header(
                        HttpHeaders.SET_COOKIE,
                        clearRefreshCookie().toString()
                )
                .build();
    }

    private ResponseCookie createRefreshCookie(String token) {

        return ResponseCookie.from("EOIMS_REFRESH_TOKEN", token)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(Duration.ofSeconds(refreshTokenExpiration))
                .build();
    }

    private ResponseCookie clearRefreshCookie() {

        return ResponseCookie.from("EOIMS_REFRESH_TOKEN", "")
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(Duration.ZERO)
                .build();
    }
}