package org.example.entity;


import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
public class Inventory {
    @Id
    private Long productId;
    private int stock;

    public Inventory() {}

    public Inventory(Long productId, int stock) {
        this.productId = productId;
        this.stock = stock;
    }

    // Getters and Setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}
