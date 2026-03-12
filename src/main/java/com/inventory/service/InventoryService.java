package com.inventory.service;

import com.inventory.dto.ProductResponse;
import com.inventory.dto.StockUpdateRequest;

import java.util.List;

public interface InventoryService {
    List<ProductResponse> getLowStockProducts(int threshold);
    ProductResponse adjustStock(Long productId, StockUpdateRequest request);
}
