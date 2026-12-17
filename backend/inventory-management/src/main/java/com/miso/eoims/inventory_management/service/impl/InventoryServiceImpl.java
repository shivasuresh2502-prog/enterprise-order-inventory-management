
package com.miso.eoims.inventory_management.service.impl;

import com.miso.eoims.inventory_management.dto.request.*;
import com.miso.eoims.inventory_management.dto.response.*;
import com.miso.eoims.inventory_management.entity.Inventory;
import com.miso.eoims.inventory_management.exception.*;
import com.miso.eoims.inventory_management.repository.InventoryRepository;
import com.miso.eoims.inventory_management.service.InventoryService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryServiceImpl(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public InventoryResponse createInventory(InventoryCreateRequest request) {

        if (inventoryRepository.existsByProductId(request.productId())) {
            throw new DuplicateInventoryException(
                    "Inventory already exists for product: " + request.productId());
        }

        Inventory inventory = new Inventory(
                request.productId(), request.availableQuantity());

        return toResponse(inventoryRepository.save(inventory));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventory(UUID productId) {
        return toResponse(findInventory(productId));
    }

    @Override
    public InventoryResponse updateStock(
            UUID productId, StockUpdateRequest request) {

        Inventory inventory = findInventory(productId);

        // Preserve existing reservations. The requested value is the
        // new available quantity, not the total quantity.
        inventory.setAvailableQuantity(request.availableQuantity());

        return toResponse(inventoryRepository.save(inventory));
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryAvailabilityResponse checkAvailability(
            UUID productId, long requestedQuantity) {

        if (requestedQuantity < 0) {
            throw new IllegalArgumentException(
                    "Requested quantity cannot be negative.");
        }

        Inventory inventory = findInventory(productId);

        return new InventoryAvailabilityResponse(
                productId,
                inventory.getAvailableQuantity(),
                inventory.getAvailableQuantity() >= requestedQuantity
        );
    }

    private Inventory findInventory(UUID productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found for product: " + productId));
    }

    private InventoryResponse toResponse(Inventory inventory) {
        long total = inventory.getAvailableQuantity()
                + inventory.getReservedQuantity();

        return new InventoryResponse(
                inventory.getId(),
                inventory.getProductId(),
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity(),
                total,
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }
}
