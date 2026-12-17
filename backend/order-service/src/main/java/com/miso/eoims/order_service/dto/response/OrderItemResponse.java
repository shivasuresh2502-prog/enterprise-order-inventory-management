package com.miso.eoims.order_service.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(

        UUID productId,

        String sku,

        String productName,

        BigDecimal unitPrice,

        Long quantity,

        BigDecimal lineTotal

) {
}