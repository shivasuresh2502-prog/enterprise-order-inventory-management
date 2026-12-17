
package com.miso.eoims.inventory_management.repository;

import com.miso.eoims.inventory_management.entity.Inventory;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface InventoryRepository
        extends JpaRepository<Inventory, UUID> {

    Optional<Inventory> findByProductId(UUID productId);

    boolean existsByProductId(UUID productId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Inventory i
        SET i.availableQuantity = i.availableQuantity - :quantity,
            i.reservedQuantity = i.reservedQuantity + :quantity,
            i.version = i.version + 1
        WHERE i.productId = :productId
          AND i.availableQuantity >= :quantity
        """)
    int reserveStock(
            @Param("productId") UUID productId,
            @Param("quantity") long quantity
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Inventory i
        SET i.reservedQuantity = i.reservedQuantity - :quantity,
            i.version = i.version + 1
        WHERE i.productId = :productId
          AND i.reservedQuantity >= :quantity
        """)
    int confirmStock(
            @Param("productId") UUID productId,
            @Param("quantity") long quantity
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Inventory i
        SET i.reservedQuantity = i.reservedQuantity - :quantity,
            i.availableQuantity = i.availableQuantity + :quantity,
            i.version = i.version + 1
        WHERE i.productId = :productId
          AND i.reservedQuantity >= :quantity
        """)
    int releaseStock(
            @Param("productId") UUID productId,
            @Param("quantity") long quantity
    );
}
