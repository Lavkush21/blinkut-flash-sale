
package com.blinkut.flashsale.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.blinkut.flashsale.entity.Inventory;
import com.blinkut.flashsale.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // API 1: Add Inventory
    @PostMapping
    public ResponseEntity<?> addInventory(
            @RequestBody Inventory inventory) {

        try {
            Inventory savedInventory =
                    inventoryService.addInventory(inventory);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedInventory);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // API 2: Get Inventory
    @GetMapping("/{storeId}/{productId}")
    public ResponseEntity<?> getInventory(
            @PathVariable Long storeId,
            @PathVariable Long productId) {

        try {
            Inventory inventory =
                    inventoryService.getInventory(storeId, productId);

            return ResponseEntity.ok(inventory);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // API 3: Reserve Stock
    @PostMapping("/reserve")
    public ResponseEntity<?> reserveStock(
            @RequestParam Long storeId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {

        try {
            boolean reserved = inventoryService.reserveStock(
                    storeId, productId, quantity);

            if (reserved) {
                return ResponseEntity.ok(
                        Map.of("message", "Stock reserved successfully"));
            }

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "message", "Insufficient available stock"));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
