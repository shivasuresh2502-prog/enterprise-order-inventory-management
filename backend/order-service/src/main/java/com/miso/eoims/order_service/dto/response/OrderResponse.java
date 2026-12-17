package com.miso.eoims.order_service.dto.response;

import com.miso.eoims.order_service.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(

        UUID id,

        String orderNumber,

        UUID customerId,

        OrderStatus status,

        BigDecimal totalAmount,

        String currency,

        String failureReason,

        List<OrderItemResponse> items,

        Instant createdAt,

        Instant updatedAt

) {
}