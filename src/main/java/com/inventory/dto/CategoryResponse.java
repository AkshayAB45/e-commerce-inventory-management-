package com.inventory.dto;

import com.inventory.entity.Category;
import lombok.Data;

/** Outbound DTO for Category - shields the entity from direct serialization. */
@Data
public class CategoryResponse {
    private Long id;
    private String name;
    private String description;
    private int productCount;

    public static CategoryResponse from(Category category) {
        CategoryResponse dto = new CategoryResponse();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setProductCount(category.getProducts() != null ? category.getProducts().size() : 0);
        return dto;
    }
}
