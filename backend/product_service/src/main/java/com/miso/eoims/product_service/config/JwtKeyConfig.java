
package com.miso.eoims.product_service.config;

import com.miso.eoims.product_service.security.PemUtils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtKeyConfig {

    @Bean
    public RSAPublicKey rsaPublicKey(
            @Value("${security.jwt.public-key}")
            Resource publicResource) throws Exception {

        return PemUtils.readPublicKey(publicResource);
    }

    @Bean
    public JwtDecoder jwtDecoder(
            RSAPublicKey rsaPublicKey,
            @Value("${security.jwt.issuer}") String issuer) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withPublicKey(rsaPublicKey)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(issuer)
        );

        return decoder;
    }
}
