
package com.miso.eoims.inventory_management.service;

import com.miso.eoims.inventory_management.dto.request.InventoryReservationRequest;
import com.miso.eoims.inventory_management.dto.response.ReservationResponse;

import java.util.UUID;

public interface InventoryReservationService {

    ReservationResponse reserveInventory(
            InventoryReservationRequest request);

    ReservationResponse getReservation(UUID orderId);

    ReservationResponse confirmReservation(UUID orderId);

    ReservationResponse releaseReservation(UUID orderId);
}
