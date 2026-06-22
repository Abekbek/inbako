package com.sembako.inventori.ui.analytics;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.sembako.inventori.data.local.entity.Transaction;
import com.sembako.inventori.data.repository.InventoryRepository;

import java.util.Calendar;
import java.util.List;


public class AnalyticsViewModel extends AndroidViewModel {

    private final InventoryRepository repository;

    private final LiveData<Double> dailySalesTotal;
    private final LiveData<Double> totalAssetValue;
    private final LiveData<Integer> dailyTransactionCount;
    private final LiveData<List<Transaction>> allTransactions;

    
    
    

    public AnalyticsViewModel(@NonNull Application application) {
        super(application);
        repository = new InventoryRepository(application);

        
        long[] todayRange = getTodayRange();
        dailySalesTotal = repository.getDailySalesTotal(todayRange[0], todayRange[1]);
        dailyTransactionCount = repository.getDailyTransactionCount(todayRange[0], todayRange[1]);

        totalAssetValue = repository.getTotalAssetValue();
        allTransactions = repository.getAllTransactions();
    }

    
    
    

    public LiveData<Double> getDailySalesTotal() {
        return dailySalesTotal;
    }

    public LiveData<Double> getTotalAssetValue() {
        return totalAssetValue;
    }

    public LiveData<Integer> getDailyTransactionCount() {
        return dailyTransactionCount;
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return allTransactions;
    }

    public LiveData<List<com.sembako.inventori.data.local.model.CategoryDistribution>> getCategoryDistribution() {
        return repository.getCategoryDistribution();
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
