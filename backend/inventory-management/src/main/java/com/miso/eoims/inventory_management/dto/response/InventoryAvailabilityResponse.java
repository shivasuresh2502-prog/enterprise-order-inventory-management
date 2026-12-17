
package com.miso.eoims.inventory_management.dto.response;

import java.util.UUID;

public record InventoryAvailabilityResponse(
        UUID productId,
        long availableQuantity,
        boolean available
) {}
