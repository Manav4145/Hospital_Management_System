package com.hms.model;

public class Medicine {
    private int id;
    private String name;
    private String description;
    private double unitPrice;
    private int stockQuantity;

    public Medicine() {}

    public Medicine(int id, String name, String description, double unitPrice, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    @Override
    public String toString() {
        return name + " ($" + unitPrice + ", Stock: " + stockQuantity + ")";
    }
}
