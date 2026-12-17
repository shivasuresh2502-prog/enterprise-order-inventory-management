package com.miso.eoims.order_service.integration.product;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.UUID;

public interface ProductLookup {

    ProductDetails getProduct(UUID productId);

    record ProductDetails(
            @JsonProperty("id")
            UUID productId,
            String sku,
            String name,
            BigDecimal price,
            boolean active
    ) {}
}