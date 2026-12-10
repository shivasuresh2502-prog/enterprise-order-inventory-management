package com.miso.eoims.auth_service.service.impl;

import com.miso.eoims.auth_service.dto.request.RegisterRequest;
import com.miso.eoims.auth_service.dto.response.RegisterResponse;
import com.miso.eoims.auth_service.entity.Role;
import com.miso.eoims.auth_service.entity.User;
import com.miso.eoims.auth_service.repository.RoleRepository;
import com.miso.eoims.auth_service.repository.UserRepository;
import com.miso.eoims.auth_service.security.CustomUserDetailsService;
import com.miso.eoims.auth_service.service.AuthResult;
import com.miso.eoims.auth_service.service.AuthService;

import com.miso.eoims.auth_service.service.RefreshTokenService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miso.eoims.auth_service.dto.request.LoginRequest;
import com.miso.eoims.auth_service.dto.response.LoginResponse;
import com.miso.eoims.auth_service.security.JwtTokenService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;
    private final CustomUserDetailsService userDetailsService;


    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService,
            RefreshTokenService refreshTokenService,
            CustomUserDetailsService userDetailsService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseThrow(() ->
                        new IllegalStateException("CUSTOMER role not configured"));
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.getRoles().add(customerRole);

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                "CUSTOMER",
                "User registered successfully"
        );
    }

    @Override
    @Transactional
    public AuthResult login(LoginRequest request) {

        String email = request.email().trim().toLowerCase();

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.password()
                        )
                );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException("Authenticated user not found"));

        String accessToken =
                jwtTokenService.generateAccessToken(authentication);

        var refresh = refreshTokenService.create(
                user,
                UUID.randomUUID()
        );

        var roles = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority()
                        .replaceFirst("^ROLE_", ""))
                .toList();

        LoginResponse response = new LoginResponse(
                accessToken,
                "Bearer",
                jwtTokenService.getExpirationSeconds(),
                email,
                roles
        );

        return new AuthResult(response, refresh.rawToken());
    }

    @Override
    @Transactional
    public AuthResult refresh(String rawRefreshToken) {

        var rotated = refreshTokenService.rotate(rawRefreshToken);

        UserDetails userDetails =
                userDetailsService.loadUserByUsername(
                        rotated.user().getEmail()
                );

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        String accessToken =
                jwtTokenService.generateAccessToken(authentication);

        var roles = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority()
                        .replaceFirst("^ROLE_", ""))
                .toList();

        LoginResponse response = new LoginResponse(
                accessToken,
                "Bearer",
                jwtTokenService.getExpirationSeconds(),
                authentication.getName(),
                roles
        );

        return new AuthResult(response, rotated.rawToken());
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }
}