package com.sembako.inventori.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.sembako.inventori.data.local.AppDatabase;
import com.sembako.inventori.data.local.dao.ProductDao;
import com.sembako.inventori.data.local.dao.TransactionDao;
import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.data.local.entity.Transaction;
import com.sembako.inventori.data.local.entity.TransactionType;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class InventoryRepository {

    
    
    
    private final ProductDao productDao;
    private final TransactionDao transactionDao;

    
    private final ExecutorService executorService;

    
    
    
    private final LiveData<List<Product>> allProducts;
    private final LiveData<List<Product>> lowStockProducts;
    private final LiveData<Double> totalAssetValue;
    private final LiveData<Integer> productCount;
    private final LiveData<Integer> lowStockCount;

    
    
    

    
    public InventoryRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        productDao = database.productDao();
        transactionDao = database.transactionDao();
        executorService = Executors.newFixedThreadPool(4);

        
        allProducts = productDao.getAllProducts();
        lowStockProducts = productDao.getLowStockProducts();
        totalAssetValue = productDao.getTotalAssetValue();
        productCount = productDao.getProductCount();
        lowStockCount = productDao.getLowStockCount();
    }

    
    
    

    
    public void insertProduct(Product product) {
        executorService.execute(() -> productDao.insert(product));
    }

    
    public void updateProduct(Product product) {
        executorService.execute(() -> productDao.update(product));
    }

    
    public void deleteProduct(Product product) {
        executorService.execute(() -> productDao.delete(product));
    }

    
    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    
    public LiveData<Product> getProductById(int productId) {
        return productDao.getProductById(productId);
    }

    
    public LiveData<List<Product>> searchProducts(String query) {
        return productDao.searchProducts(query);
    }

    
    public LiveData<List<Product>> getLowStockProducts() {
        return lowStockProducts;
    }

    
    public LiveData<Double> getTotalAssetValue() {
        return totalAssetValue;
    }

    
    public LiveData<Integer> getProductCount() {
        return productCount;
    }

    
    public LiveData<Integer> getLowStockCount() {
        return lowStockCount;
    }

    
    public LiveData<List<com.sembako.inventori.data.local.model.CategoryDistribution>> getCategoryDistribution() {
        return productDao.getCategoryDistribution();
    }

    
    
    

    
    public void recordTransaction(Transaction transaction) {
        executorService.execute(() -> {
            
            transactionDao.insert(transaction);

            
            Product product = productDao.getProductByIdSync(transaction.getProductId());
            if (product != null) {
                int newStock;
                if (transaction.getType() == TransactionType.IN) {
                    
                    newStock = product.getCurrentStock() + transaction.getQuantity();
                } else {
                    
                    newStock = Math.max(0, product.getCurrentStock() - transaction.getQuantity());
                }
                
                productDao.updateStock(product.getId(), newStock);
            }
        });
    }

    
    public LiveData<List<Transaction>> getAllTransactions() {
        return transactionDao.getAllTransactions();
    }

    
    public LiveData<List<Transaction>> getTransactionsByProductId(int productId) {
        return transactionDao.getTransactionsByProductId(productId);
    }

    
    public LiveData<Double> getDailySalesTotal(long startOfDay, long endOfDay) {
        return transactionDao.getDailySalesTotal(startOfDay, endOfDay);
    }

    
    public LiveData<Integer> getDailyTransactionCount(long startOfDay, long endOfDay) {
        return transactionDao.getDailyTransactionCount(startOfDay, endOfDay);
    }

    
    public LiveData<List<Transaction>> getRecentTransactions(int limit) {
        return transactionDao.getRecentTransactions(limit);
    }
}
