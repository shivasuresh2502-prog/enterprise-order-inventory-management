package com.miso.eoims.order_service.integration.inventory;

import java.util.UUID;

public record InventoryReservationItemRequest(
        UUID productId,
        Integer quantity
) {
}