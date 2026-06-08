package com.adso.inktrack.domain.model;

import java.math.BigDecimal;
import jakarta.persistence.Entity;

@Entity
public class Product extends AbstractEntity {

    private String name;
    private String description;
    private BigDecimal price;
    private int stock;

    public Product() {}

    public Product(String name, String description, BigDecimal price, int stock) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    
    public boolean hasStock(int quantity) {
        return this.stock >= quantity;
    }

    
    public void discountStock(int quantity) {
        if (!hasStock(quantity)) {
            throw new RuntimeException("Insufficient stock for " + name);
        }
        this.stock -= quantity;
    }
}
