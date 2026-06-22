package com.sembako.inventori.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.sembako.inventori.data.local.entity.Product;

import java.util.List;


@Dao
public interface ProductDao {

    
    
    

    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Product product);

    
    @Update
    void update(Product product);

    
    @Delete
    void delete(Product product);

    
    
    

    
    @Query("SELECT * FROM products ORDER BY product_name ASC")
    LiveData<List<Product>> getAllProducts();

    
    @Query("SELECT * FROM products WHERE id = :productId")
    LiveData<Product> getProductById(int productId);

    
    @Query("SELECT * FROM products WHERE id = :productId")
    Product getProductByIdSync(int productId);

    
    @Query("SELECT * FROM products WHERE product_name LIKE '%' || :query || '%' " +
           "OR barcode LIKE '%' || :query || '%' ORDER BY product_name ASC")
    LiveData<List<Product>> searchProducts(String query);

    
    @Query("SELECT * FROM products WHERE current_stock < min_stock_alert ORDER BY current_stock ASC")
    LiveData<List<Product>> getLowStockProducts();

    
    @Query("SELECT COALESCE(SUM(current_stock * purchase_price), 0) FROM products")
    LiveData<Double> getTotalAssetValue();

    
    @Query("SELECT COUNT(*) FROM products")
    LiveData<Integer> getProductCount();

    
    @Query("SELECT COUNT(*) FROM products WHERE current_stock < min_stock_alert")
    LiveData<Integer> getLowStockCount();

    
    @Query("UPDATE products SET current_stock = :newStock WHERE id = :productId")
    void updateStock(int productId, int newStock);

    
    @Query("SELECT category, COUNT(*) as count FROM products GROUP BY category ORDER BY count DESC")
    LiveData<List<com.sembako.inventori.data.local.model.CategoryDistribution>> getCategoryDistribution();
}
