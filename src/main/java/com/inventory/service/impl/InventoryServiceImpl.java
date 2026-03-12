package com.inventory.service.impl;

import com.inventory.dto.ProductResponse;
import com.inventory.dto.StockUpdateRequest;
import com.inventory.entity.Inventory;
import com.inventory.entity.Product;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts(int threshold) {
        return productRepository.findAllWithInventoryAndCategory()
                .stream()
                .filter(p -> p.getInventory() != null && p.getInventory().getQuantityInStock() <= threshold)
                .map(ProductResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * Adjusts inventory stock for a given product.
     *
     * Business Rules:
     * - A positive quantity means adding stock (restocking).
     * - A negative quantity means removing stock (order fulfillment).
     * - Stock can NEVER go below zero. This throws InsufficientStockException.
     */
    @Override
    public ProductResponse adjustStock(Long productId, StockUpdateRequest request) {
        log.debug("Adjusting stock for product {}: delta={}", productId, request.getQuantity());

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("No inventory record for product id: " + productId));

        int newQuantity = inventory.getQuantityInStock() + request.getQuantity();

        // Core business rule: prevent negative stock
        if (newQuantity < 0) {
            throw new InsufficientStockException(
                String.format("Insufficient stock. Requested to remove %d but only %d available for product '%s'.",
                    Math.abs(request.getQuantity()), inventory.getQuantityInStock(), product.getName())
            );
        }

        inventory.setQuantityInStock(newQuantity);

        // Optionally update warehouse location if provided
        if (request.getWarehouseLocation() != null && !request.getWarehouseLocation().isBlank()) {
            inventory.setWarehouseLocation(request.getWarehouseLocation());
        }

        inventoryRepository.save(inventory);
        log.info("Stock updated for product '{}': {} -> {}", product.getName(),
                inventory.getQuantityInStock() - request.getQuantity(), newQuantity);

        // Return refreshed product view
        return ProductResponse.from(productRepository.findAllWithInventoryAndCategory()
                .stream()
                .filter(p -> p.getId().equals(productId))
                .findFirst()
                .orElse(product));
    }
}
