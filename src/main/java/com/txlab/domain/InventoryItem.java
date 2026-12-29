package com.txlab.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

/**
 * Stock for one product. Has @Version (optimistic locking): an UPDATE only succeeds if nobody changed the row
 * since we read it. Compare with Account, which has no version (experiment 18).
 */
@Entity
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sku;

    private int stock;

    @Version
    private long version;

    protected InventoryItem() {
    }

    public InventoryItem(String sku, int stock) {
        this.sku = sku;
        this.stock = stock;
    }

    public void reserve(int quantity) {
        if (stock < quantity) {
            throw new IllegalStateException("Out of stock: " + sku);
        }
        stock -= quantity;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public int getStock() {
        return stock;
    }

    public long getVersion() {
        return version;
    }
}
