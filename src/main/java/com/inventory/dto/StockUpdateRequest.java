package com.inventory.dto;

import lombok.Data;

/**
 * DTO for stock adjustment requests.
 * A positive quantity adds stock; a negative quantity reduces it.
 * The service layer enforces that stock never goes below zero.
 */
@Data
public class StockUpdateRequest {
    /** Positive = add stock, Negative = remove stock */
    private int quantity;
    private String warehouseLocation;
}
