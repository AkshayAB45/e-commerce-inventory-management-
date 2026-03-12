package com.inventory.controller;

import com.inventory.dto.ProductResponse;
import com.inventory.dto.StockUpdateRequest;
import com.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for inventory-specific operations.
 * Base path: /api/inventory
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * PATCH /api/inventory/{productId}/adjust
     * Adjusts stock by a delta amount (positive = restock, negative = fulfill order).
     *
     * Example body to add 10 units: { "quantity": 10 }
     * Example body to remove 5 units: { "quantity": -5 }
     */
    @PatchMapping("/{productId}/adjust")
    public ResponseEntity<ProductResponse> adjustStock(@PathVariable Long productId,
                                                       @RequestBody StockUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.adjustStock(productId, request));
    }

    /**
     * GET /api/inventory/low-stock?threshold=10
     * Returns all products whose stock is at or below the given threshold.
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> getLowStockProducts(
            @RequestParam(defaultValue = "10") int threshold) {
        return ResponseEntity.ok(inventoryService.getLowStockProducts(threshold));
    }
}
