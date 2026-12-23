
package com.blinkut.flashsale.catalog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blinkut.flashsale.catalog.entity.CatalogProduct;

public interface CatalogProductRepository
        extends JpaRepository<CatalogProduct, Long> {

    Optional<CatalogProduct> findByStoreIdAndProductId(
            Long storeId,
            Long productId
    );

    List<CatalogProduct> findByStoreId(Long storeId);

    List<CatalogProduct> findByStoreIdAndAvailableQuantityGreaterThan(
            Long storeId,
            Integer quantity
    );
}
