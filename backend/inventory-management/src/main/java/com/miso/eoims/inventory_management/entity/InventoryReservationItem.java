
package com.miso.eoims.inventory_management.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "inventory_reservation_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reservation_product",
                columnNames = {"reservation_id", "product_id"}
        )
)
public class InventoryReservationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private InventoryReservation reservation;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private long quantity;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected InventoryReservationItem() {}

    public InventoryReservationItem(UUID productId, long quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    void setReservation(InventoryReservation reservation) {
        this.reservation = reservation;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public long getQuantity() { return quantity; }
}
