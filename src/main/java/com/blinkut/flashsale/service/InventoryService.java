
package com.blinkut.flashsale.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.entity.Inventory;
import com.blinkut.flashsale.repository.InventoryRepository;
import com.blinkut.flashsale.event.service.OutboxEventService;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final OutboxEventService outboxEventService;

    public InventoryService(
            InventoryRepository inventoryRepository,
            OutboxEventService outboxEventService) {

        this.inventoryRepository = inventoryRepository;
        this.outboxEventService = outboxEventService;
    }

    // 1. Add new inventory
    @Transactional
    public Inventory addInventory(Inventory inventory) {

        if (inventory == null) {
            throw new IllegalArgumentException(
                    "Inventory details are required");
        }

        if (inventory.getStoreId() == null ||
                inventory.getProductId() == null ||
                inventory.getStoreId() <= 0 ||
                inventory.getProductId() <= 0) {

            throw new IllegalArgumentException(
                    "Valid Store ID and Product ID are required");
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
    @Transactional(readOnly = true)
    public Inventory getInventory(Long storeId, Long productId) {

        validateStoreAndProduct(storeId, productId);

        return inventoryRepository
                .findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Inventory not found"));
    }

    // 3. Reserve stock safely
    @Transactional
    public boolean reserveStock(
            Long storeId,
            Long productId,
            Integer quantity) {

        validateStoreAndProduct(storeId, productId);
        validateQuantity(quantity);

        // Atomic conditional update:
        // Stock is reserved only if sufficient quantity exists.
        int updatedRows = inventoryRepository.reserveStock(
                storeId,
                productId,
                quantity);

        if (updatedRows != 1) {
            return false;
        }

        Inventory inventory = getInventory(storeId, productId);

        // Save event in the same database transaction.
        outboxEventService.saveInventoryEvent(
                storeId,
                productId,
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity());

        return true;
    }

    // 4. Release reserved stock
    @Transactional
    public void releaseStock(
            Long storeId,
            Long productId,
            Integer quantity) {

        validateStoreAndProduct(storeId, productId);
        validateQuantity(quantity);

        int updatedRows = inventoryRepository.releaseStock(
                storeId,
                productId,
                quantity);

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Unable to release reserved stock");
        }

        Inventory inventory = getInventory(storeId, productId);

        outboxEventService.saveInventoryEvent(
                storeId,
                productId,
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity());
    }

    // 5. Validate store and product IDs
    private void validateStoreAndProduct(
            Long storeId,
            Long productId) {

        if (storeId == null || productId == null ||
                storeId <= 0 || productId <= 0) {

            throw new IllegalArgumentException(
                    "Valid Store ID and Product ID are required");
        }
    }

    // 6. Validate quantity
    private void validateQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }
    }
}
