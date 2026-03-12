package com.inventory.dto;

import lombok.Data;

/** Inbound DTO for creating or updating a Category. */
@Data
public class CategoryRequest {
    private String name;
    private String description;
}
