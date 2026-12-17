
package com.miso.eoims.inventory_management.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ReservationItemRequest(
        @NotNull UUID productId,
        @Min(1) long quantity
) {}
