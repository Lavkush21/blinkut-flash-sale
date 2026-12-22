
package com.blinkut.flashsale.repository;

import com.blinkut.flashsale.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository
        extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByStoreIdAndProductId(
            Long storeId, Long productId);

    // Reserve stock
    @Modifying
    @Query(value = """
        UPDATE inventory
        SET available_quantity = available_quantity - :quantity,
            reserved_quantity = reserved_quantity + :quantity
        WHERE store_id = :storeId
          AND product_id = :productId
          AND available_quantity >= :quantity
        """, nativeQuery = true)
    int reserveStock(
            @Param("storeId") Long storeId,
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity
    );

    // Release reserved stock
    @Modifying
    @Query(value = """
        UPDATE inventory
        SET available_quantity = available_quantity + :quantity,
            reserved_quantity = reserved_quantity - :quantity
        WHERE store_id = :storeId
          AND product_id = :productId
          AND reserved_quantity >= :quantity
        """, nativeQuery = true)
    int releaseStock(
            @Param("storeId") Long storeId,
            @Param("productId") Long productId,
            @Param("quantity") Integer quantity
    );
}
