package com.sembako.inventori.ui.transaction;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sembako.inventori.R;


public class TransactionHistoryActivity extends AppCompatActivity {

    private TransactionViewModel viewModel;
    private RecyclerView rvTransactions;
    private View layoutEmpty;
    private TransactionAdapter adapter;
    private ImageView btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_history);

        
        btnBack = findViewById(R.id.btn_back);
        rvTransactions = findViewById(R.id.rv_transactions);
        layoutEmpty = findViewById(R.id.layout_empty);

        
        btnBack.setOnClickListener(v -> finish());

        
        adapter = new TransactionAdapter();
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(adapter);

        
        viewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        viewModel.getAllTransactions().observe(this, transactions -> {
            if (transactions == null || transactions.isEmpty()) {
                layoutEmpty.setVisibility(View.VISIBLE);
                rvTransactions.setVisibility(View.GONE);
            } else {
                layoutEmpty.setVisibility(View.GONE);
                rvTransactions.setVisibility(View.VISIBLE);
                adapter.submitList(transactions);
            }
        });
    }
}
