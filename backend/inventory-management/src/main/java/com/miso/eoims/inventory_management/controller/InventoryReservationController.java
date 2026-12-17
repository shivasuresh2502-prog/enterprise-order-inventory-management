package com.miso.eoims.inventory_management.controller;

import com.miso.eoims.inventory_management.dto.request.InventoryReservationRequest;
import com.miso.eoims.inventory_management.dto.response.ReservationResponse;
import com.miso.eoims.inventory_management.service.InventoryReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/inventory/reservations")
public class InventoryReservationController {

    private final InventoryReservationService reservationService;

    public InventoryReservationController(
            InventoryReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'ORDER_SERVICE')")
    public ReservationResponse reserve(
            @Valid @RequestBody InventoryReservationRequest request) {
        return reservationService.reserveInventory(request);
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'ORDER_SERVICE')")
    public ReservationResponse getReservation(@PathVariable UUID orderId) {
        return reservationService.getReservation(orderId);
    }

    @PostMapping("/{orderId}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORDER_SERVICE')")
    public ReservationResponse confirm(@PathVariable UUID orderId) {
        return reservationService.confirmReservation(orderId);
    }

    @PostMapping("/{orderId}/release")
    @PreAuthorize("hasAnyRole('ADMIN', 'ORDER_SERVICE')")
    public ReservationResponse release(@PathVariable UUID orderId) {
        return reservationService.releaseReservation(orderId);
    }
}
