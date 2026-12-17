
package com.miso.eoims.inventory_management.service;

import com.miso.eoims.inventory_management.dto.request.InventoryCreateRequest;
import com.miso.eoims.inventory_management.dto.request.StockUpdateRequest;
import com.miso.eoims.inventory_management.dto.response.InventoryAvailabilityResponse;
import com.miso.eoims.inventory_management.dto.response.InventoryResponse;

import java.util.List;
import java.util.UUID;

public interface InventoryService {

    InventoryResponse createInventory(InventoryCreateRequest request);

    List<InventoryResponse> getAllInventory();

    InventoryResponse getInventory(UUID productId);

    InventoryResponse updateStock(
            UUID productId, StockUpdateRequest request);

    InventoryAvailabilityResponse checkAvailability(
            UUID productId, long requestedQuantity);
}
