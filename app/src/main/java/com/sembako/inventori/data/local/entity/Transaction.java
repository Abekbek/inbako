package com.sembako.inventori.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;


@Entity(
    tableName = "transactions",
    foreignKeys = @ForeignKey(
        entity = Product.class,
        parentColumns = "id",
        childColumns = "product_id",
        onDelete = ForeignKey.CASCADE  
    ),
    indices = @Index(value = "product_id")  
)
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    private int id;

    
    @ColumnInfo(name = "product_id")
    private int productId;

    
    @ColumnInfo(name = "type")
    private TransactionType type;

    
    @ColumnInfo(name = "quantity")
    private int quantity;

    
    @ColumnInfo(name = "timestamp")
    private long timestamp;

    
    @ColumnInfo(name = "total_price")
    private double totalPrice;

    
    @ColumnInfo(name = "product_name")
    private String productName;

    
    
    

    public Transaction(int productId, TransactionType type, int quantity,
                       long timestamp, double totalPrice, String productName) {
        this.productId = productId;
        this.type = type;
        this.quantity = quantity;
        this.timestamp = timestamp;
        this.totalPrice = totalPrice;
        this.productName = productName;
    }

    
    
    

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }
}
