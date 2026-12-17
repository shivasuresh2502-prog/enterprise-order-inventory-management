package com.miso.eoims.inventory_management.config;

import com.miso.eoims.inventory_management.security.PemUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.nio.charset.StandardCharsets;
import java.security.interfaces.RSAPublicKey;
import java.util.List;

@Configuration
public class JwtKeyConfig {

    @Value("${security.jwt.public-key}")
    private Resource publicKeyResource;

    @Value("${security.jwt.issuer}")
    private String issuer;

    @Bean
    public JwtDecoder jwtDecoder() throws Exception {
        String pem;
        try (var inputStream = publicKeyResource.getInputStream()) {
            pem = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }

        RSAPublicKey publicKey = PemUtils.readPublicKey(pem);
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publicKey).build();

        OAuth2TokenValidator<Jwt> issuerAndTime =
                JwtValidators.createDefaultWithIssuer(issuer);

        OAuth2TokenValidator<Jwt> serviceTokenValidator = jwt -> {
            List<String> roles = jwt.getClaimAsStringList("roles");
            boolean orderService = roles != null && roles.contains("ORDER_SERVICE");

            if (!orderService) {
                return OAuth2TokenValidatorResult.success();
            }

            boolean correctAudience = jwt.getAudience() != null
                    && jwt.getAudience().contains("inventory-service");
            boolean correctType = "service".equals(
                    jwt.getClaimAsString("token_type"));

            if (correctAudience && correctType) {
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(new OAuth2Error(
                    "invalid_token",
                    "Invalid ORDER_SERVICE token audience or token type.",
                    null));
        };

        decoder.setJwtValidator(jwt -> {
            OAuth2TokenValidatorResult standard = issuerAndTime.validate(jwt);
            if (standard.hasErrors()) {
                return standard;
            }
            return serviceTokenValidator.validate(jwt);
        });

        return decoder;
    }
}
