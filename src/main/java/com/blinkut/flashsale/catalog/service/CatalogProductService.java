
package com.blinkut.flashsale.catalog.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.blinkut.flashsale.catalog.entity.CatalogProduct;
import com.blinkut.flashsale.catalog.repository.CatalogProductRepository;

@Service
public class CatalogProductService {

    private final CatalogProductRepository catalogRepository;

    public CatalogProductService(
            CatalogProductRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    // Add product to catalog
    @Transactional
    public CatalogProduct addProduct(CatalogProduct product) {

        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        if (product.getStoreId() == null || product.getStoreId() <= 0) {
            throw new IllegalArgumentException("Invalid store ID");
        }

        if (product.getProductId() == null || product.getProductId() <= 0) {
            throw new IllegalArgumentException("Invalid product ID");
        }

        if (product.getProductName() == null
                || product.getProductName().isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (product.getPrice() == null || product.getPrice() <= 0) {
            throw new IllegalArgumentException("Invalid product price");
        }

        if (product.getAvailableQuantity() == null
                || product.getAvailableQuantity() < 0) {
            throw new IllegalArgumentException("Invalid available quantity");
        }

        if (catalogRepository.findByStoreIdAndProductId(
                product.getStoreId(),
                product.getProductId()).isPresent()) {
            throw new IllegalStateException("Product already exists in catalog");
        }

        return catalogRepository.save(product);
    }

    // Get all products for a store
    @Transactional(readOnly = true)
    public List<CatalogProduct> getProductsByStore(Long storeId) {

        if (storeId == null || storeId <= 0) {
            throw new IllegalArgumentException("Invalid store ID");
        }

        return catalogRepository.findByStoreId(storeId);
    }

    // Get only products with available stock
    @Transactional(readOnly = true)
    public List<CatalogProduct> getAvailableProducts(Long storeId) {

        if (storeId == null || storeId <= 0) {
            throw new IllegalArgumentException("Invalid store ID");
        }

        return catalogRepository
                .findByStoreIdAndAvailableQuantityGreaterThan(storeId, 0);
    }

    // Get a specific product
    @Transactional(readOnly = true)
    public CatalogProduct getProduct(Long storeId, Long productId) {

        if (storeId == null || storeId <= 0
                || productId == null || productId <= 0) {
            throw new IllegalArgumentException("Invalid store or product ID");
        }

        return catalogRepository
                .findByStoreIdAndProductId(storeId, productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));
    }
}
