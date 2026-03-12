package com.inventory.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Tracks the stock level and warehouse location for a specific product.
 * This is the owning side of the Product ↔ Inventory One-to-One relationship.
 */
@Entity
@Table(name = "inventory")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * One-to-One with Product. This side owns the FK column (product_id).
     * Each inventory row maps to exactly one product.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    /** Current stock quantity. Must never go negative (enforced in service layer). */
    @Column(name = "quantity_in_stock", nullable = false)
    private int quantityInStock;

    @Column(name = "warehouse_location", length = 100)
    private String warehouseLocation;

    /**
     * Auto-updated whenever the inventory record is saved or merged.
     * Uses JPA lifecycle callbacks for portability across DB vendors.
     */
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    public void updateTimestamp() {
        this.lastUpdated = LocalDateTime.now();
    }
}
