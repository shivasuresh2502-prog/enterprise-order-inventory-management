
package com.miso.eoims.inventory_management.dto.response;

import java.util.UUID;

public record ReservationItemResponse(
        UUID productId,
        long quantity
) {}
