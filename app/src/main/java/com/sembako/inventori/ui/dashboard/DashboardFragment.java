package com.sembako.inventori.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sembako.inventori.R;
import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.ui.transaction.TransactionAdapter;
import com.sembako.inventori.util.CurrencyUtils;

import java.util.List;


public class DashboardFragment extends Fragment {

    private DashboardViewModel viewModel;

    
    private TextView tvTotalProducts;
    private TextView tvLowStockCount;
    private TextView tvDailySales;
    private TextView tvDashboardDate;

    
    private RecyclerView rvLowStockAlerts;
    private View tvNoAlerts;

    
    private RecyclerView rvRecentTransactions;
    private View tvNoTransactions;

    private TransactionAdapter transactionAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        
        initViews(view);

        
        setupRecyclerViews();

        
        observeData();
    }

    
    private void initViews(View view) {
        tvTotalProducts = view.findViewById(R.id.tv_total_products);
        tvLowStockCount = view.findViewById(R.id.tv_low_stock_count);
        tvDailySales = view.findViewById(R.id.tv_daily_sales);
        tvDashboardDate = view.findViewById(R.id.tv_dashboard_date);

        rvLowStockAlerts = view.findViewById(R.id.rv_low_stock_alerts);
        tvNoAlerts = view.findViewById(R.id.tv_no_alerts);

        rvRecentTransactions = view.findViewById(R.id.rv_recent_transactions);
        tvNoTransactions = view.findViewById(R.id.tv_no_transactions);

        
        tvDashboardDate.setText(CurrencyUtils.formatDateShort(System.currentTimeMillis()));
    }

    
    private void setupRecyclerViews() {
        
        rvLowStockAlerts.setLayoutManager(new LinearLayoutManager(getContext()));

        
        transactionAdapter = new TransactionAdapter();
        rvRecentTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRecentTransactions.setAdapter(transactionAdapter);
    }

    
    private void observeData() {
        
        viewModel.getProductCount().observe(getViewLifecycleOwner(), count -> {
            tvTotalProducts.setText(String.valueOf(count != null ? count : 0));
        });

        
        viewModel.getLowStockCount().observe(getViewLifecycleOwner(), count -> {
            tvLowStockCount.setText(String.valueOf(count != null ? count : 0));
        });

        
        viewModel.getDailySalesTotal().observe(getViewLifecycleOwner(), total -> {
            tvDailySales.setText(CurrencyUtils.formatRupiahSimple(total != null ? total : 0));
        });


        
        viewModel.getLowStockProducts().observe(getViewLifecycleOwner(), products -> {
            if (products == null || products.isEmpty()) {
                tvNoAlerts.setVisibility(View.VISIBLE);
                rvLowStockAlerts.setVisibility(View.GONE);
            } else {
                tvNoAlerts.setVisibility(View.GONE);
                rvLowStockAlerts.setVisibility(View.VISIBLE);
                
                rvLowStockAlerts.setAdapter(new LowStockAlertAdapter(products));
            }
        });

        
        viewModel.getRecentTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions == null || transactions.isEmpty()) {
                tvNoTransactions.setVisibility(View.VISIBLE);
                rvRecentTransactions.setVisibility(View.GONE);
            } else {
                tvNoTransactions.setVisibility(View.GONE);
                rvRecentTransactions.setVisibility(View.VISIBLE);
                if (transactions.size() > 5) {
                    transactions = transactions.subList(0, 5);
                }
                transactionAdapter.submitList(transactions);
            }
        });
    }

    
    
    

    
    private static class LowStockAlertAdapter extends RecyclerView.Adapter<LowStockAlertAdapter.AlertViewHolder> {

        private final List<Product> products;

        LowStockAlertAdapter(List<Product> products) {
            this.products = products;
        }

        @NonNull
        @Override
        public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_dashboard_alert, parent, false);
            return new AlertViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
            Product product = products.get(position);
            holder.tvProductName.setText(product.getProductName());
            holder.tvStockInfo.setText(String.format("Stok: %d / Min: %d",
                    product.getCurrentStock(), product.getMinStockAlert()));
            holder.tvStockCount.setText(String.valueOf(product.getCurrentStock()));
        }

        @Override
        public int getItemCount() {
            return products.size();
        }

        static class AlertViewHolder extends RecyclerView.ViewHolder {
            TextView tvProductName;
            TextView tvStockInfo;
            TextView tvStockCount;

            AlertViewHolder(@NonNull View itemView) {
                super(itemView);
                tvProductName = itemView.findViewById(R.id.tv_alert_product_name);
                tvStockInfo = itemView.findViewById(R.id.tv_alert_stock_info);
                tvStockCount = itemView.findViewById(R.id.tv_alert_stock_count);
            }
        }
    }
}
