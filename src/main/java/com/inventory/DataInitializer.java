package com.inventory;

import com.inventory.entity.Category;
import com.inventory.entity.Inventory;
import com.inventory.entity.Product;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds the in-memory H2 database with mock data on every startup.
 * This runs after Hibernate creates the schema (ddl-auto=create-drop).
 * For MySQL/production, comment out this class and use schema.sql + data.sql instead.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepo;
    private final ProductRepository productRepo;
    private final InventoryRepository inventoryRepo;

    @Override
    public void run(String... args) {
        log.info("=== Seeding database with mock data ===");

        // Categories
        Category elec = save(cat("Electronics",   "Gadgets, devices, and accessories"));
        Category clth = save(cat("Clothing",       "Apparel for men, women, and children"));
        Category home = save(cat("Home & Garden",  "Furniture, decor, and outdoor living"));
        Category sprt = save(cat("Sports",          "Equipment and apparel for all sports"));
        Category book = save(cat("Books",           "Fiction, non-fiction, and textbooks"));

        // Products + Inventory
        addProduct("Wireless Bluetooth Headphones", "ELEC-WBH-001", 89.99,  elec, 150, "Warehouse A - Shelf 3B");
        addProduct("4K Smart TV 55\"",              "ELEC-TV4-002", 599.99, elec, 42,  "Warehouse A - Shelf 1A");
        addProduct("USB-C Charging Cable 6ft",       "ELEC-USB-003", 12.99,  elec, 500, "Warehouse B - Bin 12");
        addProduct("Men's Classic Fit T-Shirt",      "CLTH-MCT-001", 24.99,  clth, 200, "Warehouse B - Shelf 5C");
        addProduct("Women's Running Leggings",        "CLTH-WRL-002", 49.99,  clth, 175, "Warehouse B - Shelf 5D");
        addProduct("Yoga Mat Premium",               "SPRT-YMP-001", 34.99,  sprt, 95,  "Warehouse C - Floor 2");
        addProduct("Stainless Steel Water Bottle",   "HOME-SWB-001", 19.99,  home, 320, "Warehouse C - Shelf 8A");
        addProduct("Ceramic Plant Pot Set",          "HOME-CPP-002", 29.99,  home, 60,  "Warehouse C - Shelf 8B");
        addProduct("Introduction to Algorithms",     "BOOK-ITA-001", 54.99,  book, 80,  "Warehouse A - Shelf 9A");
        addProduct("The Great Gatsby",               "BOOK-TGG-002", 12.99,  book, 110, "Warehouse A - Shelf 9B");
        // One low-stock item for demo
        addProduct("Portable Power Bank 20000mAh",  "ELEC-PPB-005", 44.99,  elec, 8,   "Warehouse A - Shelf 2A");
        // One out-of-stock for demo
        addProduct("Smart Watch Series X",           "ELEC-SWX-006", 199.99, elec, 0,   "Warehouse A - Shelf 2B");

        log.info("=== Mock data loaded: {} categories, {} products ===",
                categoryRepo.count(), productRepo.count());
    }

    private Category save(Category c) { return categoryRepo.save(c); }

    private Category cat(String name, String desc) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(desc);
        return c;
    }

    private void addProduct(String name, String sku, double price, Category cat, int qty, String loc) {
        Product p = new Product();
        p.setName(name);
        p.setSku(sku);
        p.setPrice(BigDecimal.valueOf(price));
        p.setCategory(cat);
        Product saved = productRepo.save(p);

        Inventory inv = new Inventory();
        inv.setProduct(saved);
        inv.setQuantityInStock(qty);
        inv.setWarehouseLocation(loc);
        inventoryRepo.save(inv);
    }
}
