
package com.miso.eoims.inventory_management.dto.response;

import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(
        UUID id,
        UUID productId,
        long availableQuantity,
        long reservedQuantity,
        long totalQuantity,
        Instant createdAt,
        Instant updatedAt
) {}
