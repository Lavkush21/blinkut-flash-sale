
package com.blinkut.flashsale.catalog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.blinkut.flashsale.catalog.entity.CatalogProduct;
import com.blinkut.flashsale.catalog.service.CatalogProductService;

@RestController
@RequestMapping("/api/catalog")
public class CatalogProductController {

    private final CatalogProductService catalogProductService;

    public CatalogProductController(CatalogProductService catalogProductService) {
        this.catalogProductService = catalogProductService;
    }

    // Add product to catalog
    @PostMapping
    public ResponseEntity<?> addProduct(@RequestBody CatalogProduct product) {
        try {
            CatalogProduct savedProduct =
                    catalogProductService.addProduct(product);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedProduct);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get all products of a store
    @GetMapping("/store/{storeId}")
    public ResponseEntity<?> getProductsByStore(
            @PathVariable Long storeId) {
        try {
            List<CatalogProduct> products =
                    catalogProductService.getProductsByStore(storeId);

            return ResponseEntity.ok(products);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get available products of a store
    @GetMapping("/store/{storeId}/available")
    public ResponseEntity<?> getAvailableProducts(
            @PathVariable Long storeId) {
        try {
            return ResponseEntity.ok(
                    catalogProductService.getAvailableProducts(storeId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Get one product
    @GetMapping("/store/{storeId}/product/{productId}")
    public ResponseEntity<?> getProduct(
            @PathVariable Long storeId,
            @PathVariable Long productId) {
        try {
            return ResponseEntity.ok(
                    catalogProductService.getProduct(storeId, productId));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}
