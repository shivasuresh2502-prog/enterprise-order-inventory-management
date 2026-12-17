
package com.miso.eoims.inventory_management.repository;

import com.miso.eoims.inventory_management.entity.InventoryReservationItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InventoryReservationItemRepository
        extends JpaRepository<InventoryReservationItem, UUID> {

    List<InventoryReservationItem> findByReservationId(UUID reservationId);
}
