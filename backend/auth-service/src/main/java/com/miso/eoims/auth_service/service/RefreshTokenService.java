
package com.miso.eoims.auth_service.service;

import com.miso.eoims.auth_service.entity.RefreshToken;
import com.miso.eoims.auth_service.entity.User;
import com.miso.eoims.auth_service.repository.RefreshTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import com.miso.eoims.auth_service.exception.InvalidRefreshTokenException;
import com.miso.eoims.auth_service.exception.RefreshTokenReuseException;


@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long expirationSeconds;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${security.jwt.refresh-token-expiration}")
            long expirationSeconds) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.expirationSeconds = expirationSeconds;
    }

    public record IssuedRefreshToken(
            String rawToken,
            RefreshToken entity) {
    }

    public record RotatedRefreshToken(
            User user,
            String rawToken) {
    }

    public IssuedRefreshToken create(
            User user,
            UUID tokenFamilyId) {

        String rawToken = generateSecureToken();

        RefreshToken token = new RefreshToken(
                user,
                hashToken(rawToken),
                tokenFamilyId,
                Instant.now().plusSeconds(expirationSeconds)
        );

        refreshTokenRepository.save(token);

        return new IssuedRefreshToken(rawToken, token);
    }

    @Transactional(noRollbackFor = RefreshTokenReuseException.class)
    public RotatedRefreshToken rotate(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }

        String hash = hashToken(rawToken);

        RefreshToken existing = refreshTokenRepository
                .findByTokenHashForUpdate(hash)
                .orElseThrow(InvalidRefreshTokenException::new);

        Instant now = Instant.now();

        // Detect an already-used refresh token.
        if (existing.getRevokedAt() != null) {

            refreshTokenRepository.revokeActiveTokensByFamily(
                    existing.getTokenFamilyId(), now);

            throw new RefreshTokenReuseException();
        }

        if (!existing.getExpiresAt().isAfter(now)) {
            existing.setRevokedAt(now);
            refreshTokenRepository.save(existing);

            throw new InvalidRefreshTokenException();
        }

        // Generate the replacement in the same token family.
        IssuedRefreshToken replacement = create(
                existing.getUser(),
                existing.getTokenFamilyId()
        );

        existing.setRevokedAt(now);
        existing.setReplacedByTokenId(
                replacement.entity().getId()
        );

        refreshTokenRepository.save(existing);

        return new RotatedRefreshToken(
                existing.getUser(),
                replacement.rawToken()
        );
    }

    @Transactional
    public void revoke(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        String hash = hashToken(rawToken);

        refreshTokenRepository.findByTokenHashForUpdate(hash)
                .ifPresent(token ->
                        refreshTokenRepository.revokeActiveTokensByFamily(
                                token.getTokenFamilyId(),
                                Instant.now()
                        )
                );
    }

    private String generateSecureToken() {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String hashToken(String rawToken) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to hash refresh token", ex);
        }
    }
}
