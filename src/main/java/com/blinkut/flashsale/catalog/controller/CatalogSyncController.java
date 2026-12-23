
package com.blinkut.flashsale.catalog.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.blinkut.flashsale.catalog.entity.CatalogProduct;
import com.blinkut.flashsale.catalog.service.CatalogSyncService;

@RestController
@RequestMapping("/api/catalog/sync")
public class CatalogSyncController {

    private final CatalogSyncService catalogSyncService;

    public CatalogSyncController(CatalogSyncService catalogSyncService) {
        this.catalogSyncService = catalogSyncService;
    }

    @PostMapping("/{storeId}/{productId}")
    public ResponseEntity<?> syncInventory(
            @PathVariable Long storeId,
            @PathVariable Long productId) {

        try {
            CatalogProduct product =
                    catalogSyncService.syncInventory(storeId, productId);

            return ResponseEntity.ok(product);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
