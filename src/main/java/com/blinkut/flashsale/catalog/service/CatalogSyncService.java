
package com.blinkut.flashsale.catalog.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.catalog.entity.CatalogProduct;
import com.blinkut.flashsale.catalog.repository.CatalogProductRepository;
import com.blinkut.flashsale.entity.Inventory;
import com.blinkut.flashsale.repository.InventoryRepository;

@Service
public class CatalogSyncService {

    private final InventoryRepository inventoryRepository;
    private final CatalogProductRepository catalogProductRepository;

    public CatalogSyncService(
            InventoryRepository inventoryRepository,
            CatalogProductRepository catalogProductRepository) {

        this.inventoryRepository = inventoryRepository;
        this.catalogProductRepository = catalogProductRepository;
    }

    @Transactional
    public CatalogProduct syncInventory(
            Long storeId, Long productId) {

        Inventory inventory = inventoryRepository
                .findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Inventory not found"));

        CatalogProduct catalogProduct = catalogProductRepository
                .findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Catalog product not found"));

        catalogProduct.setAvailableQuantity(
                inventory.getAvailableQuantity());

        return catalogProductRepository.save(catalogProduct);
    }
}
