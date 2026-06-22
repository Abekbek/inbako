package com.sembako.inventori.ui.transaction;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.sembako.inventori.data.local.entity.Transaction;
import com.sembako.inventori.data.repository.InventoryRepository;

import java.util.List;


public class TransactionViewModel extends AndroidViewModel {

    private final InventoryRepository repository;

    
    private final LiveData<List<Transaction>> allTransactions;

    
    
    

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        repository = new InventoryRepository(application);
        allTransactions = repository.getAllTransactions();
    }

    
    
    

    
    public LiveData<List<Transaction>> getAllTransactions() {
        return allTransactions;
    }

    
    public LiveData<List<Transaction>> getTransactionsByProductId(int productId) {
        return repository.getTransactionsByProductId(productId);
    }

    
    public LiveData<List<Transaction>> getRecentTransactions(int limit) {
        return repository.getRecentTransactions(limit);
    }

    
    
    

    
    public void recordTransaction(Transaction transaction) {
        repository.recordTransaction(transaction);
    }
}
