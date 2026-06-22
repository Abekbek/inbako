package com.sembako.inventori.ui.product;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.sembako.inventori.R;
import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.util.CurrencyTextWatcher;
import com.sembako.inventori.util.CurrencyUtils;


public class AddEditProductActivity extends AppCompatActivity {

    private ProductViewModel viewModel;

    
    private TextInputEditText etProductName;
    private TextInputEditText etBarcode;
    private AutoCompleteTextView dropdownCategory;
    private TextInputEditText etPurchasePrice;
    private TextInputEditText etSellingPrice;
    private TextInputEditText etCurrentStock;
    private TextInputEditText etMinStock;
    private MaterialButton btnSave;
    private TextView tvFormTitle;
    private ImageView btnBack;

    
    private Product editingProduct = null;

    
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        
        viewModel = new ViewModelProvider(this).get(ProductViewModel.class);

        
        initViews();

        
        setupCategoryDropdown();

        
        checkEditMode();

        
        setupListeners();
    }

    
    private void initViews() {
        etProductName = findViewById(R.id.et_product_name);
        etBarcode = findViewById(R.id.et_barcode);
        dropdownCategory = findViewById(R.id.dropdown_category);
        etPurchasePrice = findViewById(R.id.et_purchase_price);
        etSellingPrice = findViewById(R.id.et_selling_price);
        etCurrentStock = findViewById(R.id.et_current_stock);
        etMinStock = findViewById(R.id.et_min_stock);
        btnSave = findViewById(R.id.btn_save);
        tvFormTitle = findViewById(R.id.tv_form_title);
        btnBack = findViewById(R.id.btn_back);

        
        etPurchasePrice.addTextChangedListener(new CurrencyTextWatcher(etPurchasePrice));
        etSellingPrice.addTextChangedListener(new CurrencyTextWatcher(etSellingPrice));
    }

    
    private void setupCategoryDropdown() {
        String[] categories = getResources().getStringArray(R.array.product_categories);
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categories
        ) {
            @androidx.annotation.NonNull
            @Override
            public android.widget.Filter getFilter() {
                return new android.widget.Filter() {
                    @Override
                    protected FilterResults performFiltering(CharSequence constraint) {
                        FilterResults results = new FilterResults();
                        results.values = categories;
                        results.count = categories.length;
                        return results;
                    }

                    @Override
                    protected void publishResults(CharSequence constraint, FilterResults results) {
                        notifyDataSetChanged();
                    }
                };
            }
        };
        dropdownCategory.setAdapter(categoryAdapter);
    }

    
    private void checkEditMode() {
        int productId = getIntent().getIntExtra("product_id", -1);

        if (productId != -1) {
            
            isEditMode = true;
            tvFormTitle.setText(R.string.title_edit_product);
            btnSave.setText(R.string.btn_update);

            
            viewModel.getProductById(productId).observe(this, product -> {
                if (product != null && editingProduct == null) {
                    editingProduct = product;
                    populateForm(product);
                }
            });
        }
    }

    
    private void populateForm(Product product) {
        etProductName.setText(product.getProductName());
        etBarcode.setText(product.getBarcode());
        dropdownCategory.setText(product.getCategory(), false);
        etPurchasePrice.setText(CurrencyUtils.formatRupiahSimple(product.getPurchasePrice()));
        etSellingPrice.setText(CurrencyUtils.formatRupiahSimple(product.getSellingPrice()));
        etCurrentStock.setText(String.valueOf(product.getCurrentStock()));
        etMinStock.setText(String.valueOf(product.getMinStockAlert()));
    }

    
    private void setupListeners() {
        
        btnBack.setOnClickListener(v -> finish());

        
        btnSave.setOnClickListener(v -> saveProduct());

        dropdownCategory.setOnClickListener(v -> {
            android.view.View view = getCurrentFocus();
            if (view != null) {
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
                }
                view.clearFocus();
            }
            dropdownCategory.showDropDown();
        });
    }

    
    private void saveProduct() {
        
        String name = getFieldValue(etProductName);
        String barcode = getFieldValue(etBarcode);
        String category = dropdownCategory.getText().toString().trim();
        String purchasePriceStr = getFieldValue(etPurchasePrice);
        String sellingPriceStr = getFieldValue(etSellingPrice);
        String currentStockStr = getFieldValue(etCurrentStock);
        String minStockStr = getFieldValue(etMinStock);

        
        if (name.isEmpty() || category.isEmpty() || purchasePriceStr.isEmpty()
                || sellingPriceStr.isEmpty() || currentStockStr.isEmpty() || minStockStr.isEmpty()) {
            Toast.makeText(this, R.string.msg_fill_required, Toast.LENGTH_SHORT).show();
            return;
        }

        
        double purchasePrice;
        double sellingPrice;
        int currentStock;
        int minStock;

        try {
            purchasePrice = CurrencyUtils.parseRupiah(purchasePriceStr);
            sellingPrice = CurrencyUtils.parseRupiah(sellingPriceStr);
            currentStock = Integer.parseInt(currentStockStr);
            minStock = Integer.parseInt(minStockStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.msg_fill_required, Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode && editingProduct != null) {
            
            editingProduct.setProductName(name);
            editingProduct.setBarcode(barcode);
            editingProduct.setCategory(category);
            editingProduct.setPurchasePrice(purchasePrice);
            editingProduct.setSellingPrice(sellingPrice);
            editingProduct.setCurrentStock(currentStock);
            editingProduct.setMinStockAlert(minStock);

            viewModel.update(editingProduct);
            Toast.makeText(this, R.string.msg_product_updated, Toast.LENGTH_SHORT).show();
        } else {
            
            Product newProduct = new Product(
                    name, barcode, category,
                    purchasePrice, sellingPrice,
                    currentStock, minStock
            );
            viewModel.insert(newProduct);
            Toast.makeText(this, R.string.msg_product_saved, Toast.LENGTH_SHORT).show();
        }

        
        finish();
    }

    
    private String getFieldValue(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
