package com.paytmbiz.copilot.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory_items")
public class InventoryItemEntity {

    @Id
    private String id;
    private String name;
    private String category;
    private int stock;
    private String unit;
    private int dailyVelocity;
    private double daysRemaining;
    private int reorderLevel;
    private String supplier;
    private String supplierPhone;
    private double price;
    private double costPrice;
    private String status; // out_of_stock | low_stock | healthy

    public InventoryItemEntity() {}

    public InventoryItemEntity(
            String id,
            String name,
            String category,
            int stock,
            String unit,
            int dailyVelocity,
            double daysRemaining,
            int reorderLevel,
            String supplier,
            String supplierPhone,
            double price,
            double costPrice,
            String status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.stock = stock;
        this.unit = unit;
        this.dailyVelocity = dailyVelocity;
        this.daysRemaining = daysRemaining;
        this.reorderLevel = reorderLevel;
        this.supplier = supplier;
        this.supplierPhone = supplierPhone;
        this.price = price;
        this.costPrice = costPrice;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public int getDailyVelocity() { return dailyVelocity; }
    public void setDailyVelocity(int dailyVelocity) { this.dailyVelocity = dailyVelocity; }
    public double getDaysRemaining() { return daysRemaining; }
    public void setDaysRemaining(double daysRemaining) { this.daysRemaining = daysRemaining; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }
    public String getSupplierPhone() { return supplierPhone; }
    public void setSupplierPhone(String supplierPhone) { this.supplierPhone = supplierPhone; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getCostPrice() { return costPrice; }
    public void setCostPrice(double costPrice) { this.costPrice = costPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
