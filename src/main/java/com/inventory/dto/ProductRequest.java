package com.inventory.dto;

import lombok.Data;
import java.math.BigDecimal;

/** Inbound DTO for creating or updating a Product. */
@Data
public class ProductRequest {
    private String name;
    private String sku;
    private BigDecimal price;
    private Long categoryId;

    // Initial stock details (optional - used at creation time)
    private Integer initialStock;
    private String warehouseLocation;
}
