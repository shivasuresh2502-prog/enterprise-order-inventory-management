package com.miso.eoims.order_service.integration.inventory;

import java.util.List;
import java.util.UUID;

public record InventoryReservationRequest(
        UUID orderId,
        List<InventoryReservationItemRequest> items
) {
}