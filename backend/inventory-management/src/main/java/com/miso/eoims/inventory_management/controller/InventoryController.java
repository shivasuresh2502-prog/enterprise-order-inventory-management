
package com.miso.eoims.inventory_management.controller;

import com.miso.eoims.inventory_management.dto.request.*;
import com.miso.eoims.inventory_management.dto.response.*;
import com.miso.eoims.inventory_management.service.InventoryService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public InventoryResponse createInventory(
            @Valid @RequestBody InventoryCreateRequest request) {
        return inventoryService.createInventory(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public List<InventoryResponse> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    @GetMapping("/{productId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public InventoryResponse getInventory(@PathVariable UUID productId) {
        return inventoryService.getInventory(productId);
    }

    @PutMapping("/{productId}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public InventoryResponse updateStock(
            @PathVariable UUID productId,
            @Valid @RequestBody StockUpdateRequest request) {
        return inventoryService.updateStock(productId, request);
    }

    @GetMapping("/{productId}/availability")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public InventoryAvailabilityResponse checkAvailability(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "1") long quantity) {
        return inventoryService.checkAvailability(productId, quantity);
    }
}
