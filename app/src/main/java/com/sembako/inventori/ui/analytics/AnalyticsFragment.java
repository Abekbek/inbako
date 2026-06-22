package com.sembako.inventori.ui.analytics;

import android.content.Intent;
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
import com.sembako.inventori.ui.transaction.StockTransactionActivity;
import com.sembako.inventori.ui.transaction.TransactionAdapter;
import com.sembako.inventori.ui.transaction.TransactionHistoryActivity;
import com.sembako.inventori.util.CurrencyUtils;
import com.sembako.inventori.data.local.model.CategoryDistribution;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.List;


public class AnalyticsFragment extends Fragment {

    private AnalyticsViewModel viewModel;

    
    private TextView tvDailySales;
    private TextView tvTransactionCount;
    private TextView tvTotalAssets;

    
    private RecyclerView rvTransactions;
    private View tvNoTransactions;
    private TransactionAdapter transactionAdapter;

    
    private PieChart pieChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analytics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        
        viewModel = new ViewModelProvider(this).get(AnalyticsViewModel.class);

        
        initViews(view);

        
        setupPieChart();

        
        setupRecyclerView();

        
        observeData();
    }

    
    private void initViews(View view) {
        tvDailySales = view.findViewById(R.id.tv_analytics_daily_sales);
        tvTransactionCount = view.findViewById(R.id.tv_analytics_transaction_count);
        tvTotalAssets = view.findViewById(R.id.tv_analytics_total_assets);
        rvTransactions = view.findViewById(R.id.rv_all_transactions);
        tvNoTransactions = view.findViewById(R.id.tv_no_transactions);
        pieChart = view.findViewById(R.id.chart_category);

        TextView btnRecordNewTransaction = view.findViewById(R.id.btn_record_new_transaction);
        if (btnRecordNewTransaction != null) {
            btnRecordNewTransaction.setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), StockTransactionActivity.class);
                startActivity(intent);
            });
        }

        
        TextView tvViewAll = view.findViewById(R.id.tv_view_all);
        if (tvViewAll != null) {
            tvViewAll.setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), TransactionHistoryActivity.class);
                startActivity(intent);
            });
        }
    }

    
    private void setupPieChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleRadius(0f);
        pieChart.setDrawEntryLabels(false);
        pieChart.setUsePercentValues(false);

        Legend legend = pieChart.getLegend();
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setWordWrapEnabled(true);
        legend.setDrawInside(false);
        legend.setTextSize(12f);
        legend.setForm(Legend.LegendForm.CIRCLE);
    }

    
    private void setupRecyclerView() {
        transactionAdapter = new TransactionAdapter();
        rvTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTransactions.setAdapter(transactionAdapter);
    }

    
    private void observeData() {
        
        viewModel.getDailySalesTotal().observe(getViewLifecycleOwner(), total -> {
            tvDailySales.setText(CurrencyUtils.formatRupiahSimple(total != null ? total : 0));
        });

        
        viewModel.getDailyTransactionCount().observe(getViewLifecycleOwner(), count -> {
            int c = count != null ? count : 0;
            tvTransactionCount.setText(c + " transaksi hari ini");
        });

        
        viewModel.getTotalAssetValue().observe(getViewLifecycleOwner(), total -> {
            tvTotalAssets.setText(CurrencyUtils.formatRupiahSimple(total != null ? total : 0));
        });

        
        viewModel.getCategoryDistribution().observe(getViewLifecycleOwner(), distributions -> {
            if (distributions != null && !distributions.isEmpty()) {
                List<PieEntry> entries = new ArrayList<>();
                for (CategoryDistribution dist : distributions) {
                    entries.add(new PieEntry(dist.count, dist.category));
                }

                PieDataSet dataSet = new PieDataSet(entries, "");
                
                
                ArrayList<Integer> colors = new ArrayList<>();
                String[] colorHexCodes = new String[] {
                        "#1565C0", 
                        "#FF8F00", 
                        "#2E7D32", 
                        "#D50000", 
                        "#6A1B9A", 
                        "#00838F", 
                        "#FF4081", 
                        "#AEEA00", 
                        "#3D5AFE", 
                        "#FF6D00", 
                        "#00E5FF", 
                        "#AA00FF", 
                        "#1DE9B6", 
                        "#FFC400", 
                        "#00B0FF", 
                        "#76FF03", 
                        "#F50057", 
                        "#3E2723", 
                        "#263238", 
                        "#880E4F", 
                        "#004D40", 
                        "#E65100", 
                        "#1B5E20", 
                        "#827717", 
                        "#01579B", 
                        "#4A148C", 
                        "#BF360C", 
                        "#006064", 
                        "#311B92", 
                        "#F44336", 
                        "#9C27B0", 
                        "#03A9F4", 
                        "#4CAF50", 
                        "#FFEB3B", 
                        "#FF9800", 
                        "#795548", 
                        "#9E9E9E", 
                        "#607D8B"  
                };
                
                for (String hex : colorHexCodes) {
                    colors.add(Color.parseColor(hex));
                }
                
                
                float goldenHue = 0.11f;
                for (int i = colors.size(); i < Math.max(100, distributions.size()); i++) {
                    goldenHue += 0.618033988749895f; 
                    goldenHue %= 1.0f;
                    colors.add(Color.HSVToColor(new float[]{goldenHue * 360f, 0.75f, 0.9f}));
                }
                
                dataSet.setColors(colors);
                dataSet.setSliceSpace(3f);
                dataSet.setSelectionShift(5f);

                PieData data = new PieData(dataSet);
                data.setValueTextSize(14f);
                data.setValueTextColor(Color.WHITE);
                data.setValueFormatter(new ValueFormatter() {
                    @Override
                    public String getFormattedValue(float value) {
                        return String.valueOf((int) value);
                    }
                });

                pieChart.setData(data);
                pieChart.invalidate(); 
                pieChart.animateY(1400); 
            } else {
                pieChart.clear();
            }
        });

        
        viewModel.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions == null || transactions.isEmpty()) {
                tvNoTransactions.setVisibility(View.VISIBLE);
                rvTransactions.setVisibility(View.GONE);
            } else {
                tvNoTransactions.setVisibility(View.GONE);
                rvTransactions.setVisibility(View.VISIBLE);
                if (transactions.size() > 5) {
                    transactions = transactions.subList(0, 5);
                }
                transactionAdapter.submitList(transactions);
            }
        });
    }
}
