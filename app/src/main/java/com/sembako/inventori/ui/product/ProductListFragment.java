package com.sembako.inventori.ui.product;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.sembako.inventori.R;
import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.ui.transaction.StockTransactionActivity;

import java.util.ArrayList;
import java.util.List;


public class ProductListFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private ProductViewModel viewModel;
    private ProductAdapter adapter;

    private RecyclerView rvProducts;
    private LinearLayout layoutEmpty;
    private EditText etSearch;
    private TextView tvProductCount;

    private List<Product> rawProductsList = new ArrayList<>();
    private String currentSelectedCategory = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        
        viewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        
        initViews(view);

        
        setupRecyclerView();

        
        setupSearch();

        
        setupFab(view);

        
        View btnFilter = view.findViewById(R.id.btn_filter);
        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> {
                showFilterDialog();
            });
        }

        
        observeData();
    }

    
    private void initViews(View view) {
        rvProducts = view.findViewById(R.id.rv_products);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        etSearch = view.findViewById(R.id.et_search);
        tvProductCount = view.findViewById(R.id.tv_product_count);
    }

    
    private void setupRecyclerView() {
        adapter = new ProductAdapter(this);
        rvProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        rvProducts.setAdapter(adapter);
    }

    
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    
    private void setupFab(View view) {
        FloatingActionButton fab = view.findViewById(R.id.fab_add_product);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddEditProductActivity.class);
            startActivity(intent);
        });
    }

    
    private void showFilterDialog() {
        if (currentSelectedCategory == null) {
            currentSelectedCategory = getString(R.string.category_all);
        }

        String[] categories = getResources().getStringArray(R.array.product_categories);
        String[] allCategories = new String[categories.length + 1];
        allCategories[0] = getString(R.string.category_all);
        System.arraycopy(categories, 0, allCategories, 1, categories.length);

        int checkedItem = 0;
        for (int i = 0; i < allCategories.length; i++) {
            if (allCategories[i].equals(currentSelectedCategory)) {
                checkedItem = i;
                break;
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.label_filter)
                .setSingleChoiceItems(allCategories, checkedItem, (dialog, which) -> {
                    currentSelectedCategory = allCategories[which];
                    filterAndDisplayProducts();
                    dialog.dismiss();
                })
                .show();
    }

    private void observeData() {
        viewModel.getFilteredProducts().observe(getViewLifecycleOwner(), products -> {
            if (products == null) {
                rawProductsList = new ArrayList<>();
            } else {
                rawProductsList = products;
            }
            filterAndDisplayProducts();
        });
    }

    
    
    

    
    @Override
    public void onProductClick(Product product) {
        Intent intent = new Intent(getContext(), AddEditProductActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    
    @Override
    public void onStockClick(Product product) {
        Intent intent = new Intent(getContext(), StockTransactionActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    
    @Override
    public void onDeleteClick(Product product) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(String.format(getString(R.string.dialog_delete_message),
                        product.getProductName()))
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                    viewModel.delete(product);
                    Snackbar.make(requireView(),
                             R.string.msg_product_deleted,
                             Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.dialog_no, null)
                .show();
    }

    
    private void filterAndDisplayProducts() {
        if (currentSelectedCategory == null) {
            currentSelectedCategory = getString(R.string.category_all);
        }

        List<Product> filtered = new ArrayList<>();
        String allCategoryStr = getString(R.string.category_all);

        for (Product p : rawProductsList) {
            if (currentSelectedCategory.equals(allCategoryStr) || currentSelectedCategory.equals(p.getCategory())) {
                filtered.add(p);
            }
        }

        if (filtered.isEmpty()) {
            rvProducts.setVisibility(View.GONE);
            layoutEmpty.setVisibility(View.VISIBLE);
            tvProductCount.setText("0 produk");
        } else {
            rvProducts.setVisibility(View.VISIBLE);
            layoutEmpty.setVisibility(View.GONE);
            adapter.submitList(filtered);
            tvProductCount.setText(filtered.size() + " produk");
        }
    }
}
