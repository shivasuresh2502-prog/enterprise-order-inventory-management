
package com.miso.eoims.inventory_management.dto.response;

import com.miso.eoims.inventory_management.entity.ReservationStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReservationResponse(
        UUID id,
        UUID orderId,
        ReservationStatus status,
        List<ReservationItemResponse> items,
        Instant createdAt,
        Instant updatedAt
) {}
