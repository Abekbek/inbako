package com.sembako.inventori.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "products")
public class Product {

    @PrimaryKey(autoGenerate = true)
    private int id;

    
    @ColumnInfo(name = "product_name")
    private String productName;

    
    @ColumnInfo(name = "barcode")
    private String barcode;

    
    @ColumnInfo(name = "category")
    private String category;

    
    @ColumnInfo(name = "purchase_price")
    private double purchasePrice;

    
    @ColumnInfo(name = "selling_price")
    private double sellingPrice;

    
    @ColumnInfo(name = "current_stock")
    private int currentStock;

    
    @ColumnInfo(name = "min_stock_alert")
    private int minStockAlert;

    
    
    

    public Product(String productName, String barcode, String category,
                   double purchasePrice, double sellingPrice,
                   int currentStock, int minStockAlert) {
        this.productName = productName;
        this.barcode = barcode;
        this.category = category;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.currentStock = currentStock;
        this.minStockAlert = minStockAlert;
    }

    
    
    

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }

    public int getMinStockAlert() {
        return minStockAlert;
    }

    public void setMinStockAlert(int minStockAlert) {
        this.minStockAlert = minStockAlert;
    }

    
    public boolean isLowStock() {
        return currentStock < minStockAlert;
    }
}
