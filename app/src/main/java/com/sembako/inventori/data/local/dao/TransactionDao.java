package com.sembako.inventori.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.sembako.inventori.data.local.entity.Transaction;

import java.util.List;


@Dao
public interface TransactionDao {

    
    @Insert
    void insert(Transaction transaction);

    
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    LiveData<List<Transaction>> getAllTransactions();

    
    @Query("SELECT * FROM transactions WHERE product_id = :productId ORDER BY timestamp DESC")
    LiveData<List<Transaction>> getTransactionsByProductId(int productId);

    
    @Query("SELECT COALESCE(SUM(total_price), 0) FROM transactions " +
           "WHERE type = 'OUT' AND timestamp >= :startOfDay AND timestamp <= :endOfDay")
    LiveData<Double> getDailySalesTotal(long startOfDay, long endOfDay);

    
    @Query("SELECT * FROM transactions WHERE timestamp >= :startTime AND timestamp <= :endTime " +
           "ORDER BY timestamp DESC")
    LiveData<List<Transaction>> getTransactionsByDateRange(long startTime, long endTime);

    
    @Query("SELECT COUNT(*) FROM transactions WHERE timestamp >= :startOfDay AND timestamp <= :endOfDay")
    LiveData<Integer> getDailyTransactionCount(long startOfDay, long endOfDay);

    
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT :limit")
    LiveData<List<Transaction>> getRecentTransactions(int limit);
}
