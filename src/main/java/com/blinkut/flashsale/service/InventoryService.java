
package com.blinkut.flashsale.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.entity.Inventory;
import com.blinkut.flashsale.repository.InventoryRepository;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    // 1. Add new inventory
    public Inventory addInventory(Inventory inventory) {

        if (inventory == null) {
            throw new IllegalArgumentException(
                    "Inventory details are required");
        }

        if (inventory.getStoreId() == null ||
            inventory.getProductId() == null) {
            throw new IllegalArgumentException(
                    "Store ID and Product ID are required");
        }

        if (inventory.getStoreId() <= 0 ||
            inventory.getProductId() <= 0) {
            throw new IllegalArgumentException(
                    "Store ID and Product ID must be positive");
        }

        if (inventory.getAvailableQuantity() == null ||
            inventory.getReservedQuantity() == null) {
            throw new IllegalArgumentException(
                    "Stock quantities are required");
        }

        if (inventory.getAvailableQuantity() < 0 ||
            inventory.getReservedQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Stock quantities cannot be negative");
        }

        Optional<Inventory> existingInventory =
                inventoryRepository.findByStoreIdAndProductId(
                        inventory.getStoreId(),
                        inventory.getProductId());

        if (existingInventory.isPresent()) {
            throw new IllegalArgumentException(
                    "Inventory already exists for this store and product");
        }

        return inventoryRepository.save(inventory);
    }

    // 2. Get inventory
    public Inventory getInventory(Long storeId, Long productId) {

        if (storeId == null || productId == null ||
            storeId <= 0 || productId <= 0) {
            throw new IllegalArgumentException(
                    "Valid Store ID and Product ID are required");
        }

        return inventoryRepository
                .findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Inventory not found"));
    }

    // 3. Reserve stock
    @Transactional
    public boolean reserveStock(
            Long storeId,
            Long productId,
            Integer quantity) {

        if (storeId == null || productId == null ||
            storeId <= 0 || productId <= 0) {
            throw new IllegalArgumentException(
                    "Valid Store ID and Product ID are required");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        int updatedRows = inventoryRepository.reserveStock(
                storeId, productId, quantity);

        return updatedRows == 1;
    }

    // 4. Release reserved stock
    @Transactional
    public void releaseStock(
            Long storeId,
            Long productId,
            Integer quantity) {

        if (storeId == null || productId == null ||
            storeId <= 0 || productId <= 0) {
            throw new IllegalArgumentException(
                    "Valid Store ID and Product ID are required");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        int updatedRows = inventoryRepository.releaseStock(
                storeId, productId, quantity);

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Unable to release reserved stock");
        }
    }
}
