package com.miso.eoims.inventory_management.service.impl;

import com.miso.eoims.inventory_management.dto.request.InventoryReservationRequest;
import com.miso.eoims.inventory_management.dto.request.ReservationItemRequest;
import com.miso.eoims.inventory_management.dto.response.ReservationItemResponse;
import com.miso.eoims.inventory_management.dto.response.ReservationResponse;
import com.miso.eoims.inventory_management.entity.InventoryReservation;
import com.miso.eoims.inventory_management.entity.InventoryReservationItem;
import com.miso.eoims.inventory_management.entity.ReservationStatus;
import com.miso.eoims.inventory_management.exception.InsufficientStockException;
import com.miso.eoims.inventory_management.exception.InvalidReservationStateException;
import com.miso.eoims.inventory_management.exception.ReservationNotFoundException;
import com.miso.eoims.inventory_management.repository.InventoryRepository;
import com.miso.eoims.inventory_management.repository.InventoryReservationRepository;
import com.miso.eoims.inventory_management.service.InventoryReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class InventoryReservationServiceImpl
        implements InventoryReservationService {

    private final InventoryRepository inventoryRepository;
    private final InventoryReservationRepository reservationRepository;

    public InventoryReservationServiceImpl(
            InventoryRepository inventoryRepository,
            InventoryReservationRepository reservationRepository) {
        this.inventoryRepository = inventoryRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public ReservationResponse reserveInventory(InventoryReservationRequest request) {
        // TreeMap gives every transaction the same product lock/update order.
        Map<UUID, Long> quantities = request.items().stream()
                .collect(Collectors.groupingBy(
                        ReservationItemRequest::productId,
                        TreeMap::new,
                        Collectors.summingLong(ReservationItemRequest::quantity)));

        if (reservationRepository.existsByOrderId(request.orderId())) {
            throw new InvalidReservationStateException(
                    "A reservation already exists for order: " + request.orderId());
        }

        InventoryReservation reservation =
                new InventoryReservation(request.orderId());

        // Flush early so the database unique constraint arbitrates concurrent
        // requests for the same orderId before any stock is changed.
        reservationRepository.saveAndFlush(reservation);

        for (Map.Entry<UUID, Long> entry : quantities.entrySet()) {
            int updated = inventoryRepository.reserveStock(
                    entry.getKey(), entry.getValue());

            if (updated == 0) {
                throw new InsufficientStockException(
                        "Insufficient stock or inventory not found for product: "
                                + entry.getKey());
            }

            reservation.addItem(new InventoryReservationItem(
                    entry.getKey(), entry.getValue()));
        }

        return toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservation(UUID orderId) {
        return toResponse(findReservation(orderId));
    }

    @Override
    public ReservationResponse confirmReservation(UUID orderId) {
        InventoryReservation reservation = findReservationForUpdate(orderId);
        requireReserved(reservation);

        // Items are ordered by product UUID to avoid inconsistent lock ordering.
        for (InventoryReservationItem item : orderedItems(reservation)) {
            int updated = inventoryRepository.confirmStock(
                    item.getProductId(), item.getQuantity());
            if (updated == 0) {
                throw new IllegalStateException(
                        "Unable to confirm reserved stock for product: "
                                + item.getProductId());
            }
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        return toResponse(reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponse releaseReservation(UUID orderId) {
        InventoryReservation reservation = findReservationForUpdate(orderId);
        requireReserved(reservation);

        for (InventoryReservationItem item : orderedItems(reservation)) {
            int updated = inventoryRepository.releaseStock(
                    item.getProductId(), item.getQuantity());
            if (updated == 0) {
                throw new IllegalStateException(
                        "Unable to release reserved stock for product: "
                                + item.getProductId());
            }
        }

        reservation.setStatus(ReservationStatus.RELEASED);
        return toResponse(reservationRepository.save(reservation));
    }

    private List<InventoryReservationItem> orderedItems(
            InventoryReservation reservation) {
        return reservation.getItems().stream()
                .sorted((a, b) -> a.getProductId().compareTo(b.getProductId()))
                .toList();
    }

    private void requireReserved(InventoryReservation reservation) {
        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new InvalidReservationStateException(
                    "Only RESERVED reservations can be confirmed or released. "
                            + "Current status: " + reservation.getStatus());
        }
    }

    private InventoryReservation findReservation(UUID orderId) {
        return reservationRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ReservationNotFoundException(
                        "Reservation not found for order: " + orderId));
    }

    private InventoryReservation findReservationForUpdate(UUID orderId) {
        return reservationRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> new ReservationNotFoundException(
                        "Reservation not found for order: " + orderId));
    }

    private ReservationResponse toResponse(InventoryReservation reservation) {
        List<ReservationItemResponse> items = reservation.getItems().stream()
                .map(item -> new ReservationItemResponse(
                        item.getProductId(), item.getQuantity()))
                .toList();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getStatus(),
                items,
                reservation.getCreatedAt(),
                reservation.getUpdatedAt());
    }
}
