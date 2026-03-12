package com.inventory.dto;

import com.inventory.entity.Product;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Outbound DTO: flat view of a product with its inventory info — ideal for dashboard tables. */
@Data
public class ProductResponse {
    private Long id;
    private String name;
    private String sku;
    private BigDecimal price;
    private String categoryName;
    private Long categoryId;

    // Flattened inventory fields
    private Integer quantityInStock;
    private String warehouseLocation;
    private LocalDateTime lastUpdated;

    public static ProductResponse from(Product product) {
        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setSku(product.getSku());
        dto.setPrice(product.getPrice());

        if (product.getCategory() != null) {
            dto.setCategoryName(product.getCategory().getName());
            dto.setCategoryId(product.getCategory().getId());
        }

        if (product.getInventory() != null) {
            dto.setQuantityInStock(product.getInventory().getQuantityInStock());
            dto.setWarehouseLocation(product.getInventory().getWarehouseLocation());
            dto.setLastUpdated(product.getInventory().getLastUpdated());
        } else {
            dto.setQuantityInStock(0);
        }

        return dto;
    }
}
