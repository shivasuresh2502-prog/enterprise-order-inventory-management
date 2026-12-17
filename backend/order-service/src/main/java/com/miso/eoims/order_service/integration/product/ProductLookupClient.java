package com.miso.eoims.order_service.integration.product;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductLookupClient implements ProductLookup {

    private final RestClient restClient;

    public ProductLookupClient(
            RestClient.Builder builder,
            @Value("${services.product.base-url}") String productBaseUrl
    ) {
        this.restClient = builder
                .baseUrl(productBaseUrl)
                .build();
    }

    @Override
    public ProductDetails getProduct(java.util.UUID productId) {

        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new IllegalStateException(
                    "Customer JWT authentication is required for product lookup"
            );
        }

        String customerToken = jwtAuth.getToken().getTokenValue();

        return restClient
                .get()
                .uri("/api/products/{productId}", productId)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + customerToken
                )
                .retrieve()
                .body(ProductDetails.class);
    }
}