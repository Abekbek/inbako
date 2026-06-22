package com.sembako.inventori.ui.dashboard;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.data.local.entity.Transaction;
import com.sembako.inventori.data.repository.InventoryRepository;

import java.util.Calendar;
import java.util.List;


public class DashboardViewModel extends AndroidViewModel {

    private final InventoryRepository repository;

    private final LiveData<Integer> productCount;
    private final LiveData<Integer> lowStockCount;
    private final LiveData<List<Product>> lowStockProducts;
    private final LiveData<Double> totalAssetValue;
    private final LiveData<Double> dailySalesTotal;
    private final LiveData<Integer> dailyTransactionCount;
    private final LiveData<List<Transaction>> recentTransactions;

    
    
    

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        repository = new InventoryRepository(application);

        
        productCount = repository.getProductCount();
        lowStockCount = repository.getLowStockCount();
        lowStockProducts = repository.getLowStockProducts();
        totalAssetValue = repository.getTotalAssetValue();

        
        long[] todayRange = getTodayRange();
        dailySalesTotal = repository.getDailySalesTotal(todayRange[0], todayRange[1]);
        dailyTransactionCount = repository.getDailyTransactionCount(todayRange[0], todayRange[1]);

        
        recentTransactions = repository.getRecentTransactions(10);
    }

    
    
    

    public LiveData<Integer> getProductCount() {
        return productCount;
    }

    public LiveData<Integer> getLowStockCount() {
        return lowStockCount;
    }

    public LiveData<List<Product>> getLowStockProducts() {
        return lowStockProducts;
    }

    public LiveData<Double> getTotalAssetValue() {
        return totalAssetValue;
    }

    public LiveData<Double> getDailySalesTotal() {
        return dailySalesTotal;
    }

    public LiveData<Integer> getDailyTransactionCount() {
        return dailyTransactionCount;
    }

    public LiveData<List<Transaction>> getRecentTransactions() {
        return recentTransactions;
    }

    
    
    

    
    private long[] getTodayRange() {
        Calendar calendar = Calendar.getInstance();

        
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startOfDay = calendar.getTimeInMillis();

        
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        long endOfDay = calendar.getTimeInMillis();

        return new long[]{startOfDay, endOfDay};
    }
}
