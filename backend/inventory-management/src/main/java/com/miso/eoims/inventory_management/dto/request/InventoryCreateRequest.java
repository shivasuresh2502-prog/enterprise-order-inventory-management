
package com.miso.eoims.inventory_management.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record InventoryCreateRequest(
        @NotNull UUID productId,
        @Min(0) long availableQuantity
) {}
