
package com.miso.eoims.inventory_management.dto.request;

import jakarta.validation.constraints.Min;

public record StockUpdateRequest(
        @Min(0) long availableQuantity
) {}
