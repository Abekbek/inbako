package com.sembako.inventori.ui.transaction;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import android.graphics.Color;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.sembako.inventori.R;
import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.data.local.entity.Transaction;
import com.sembako.inventori.data.local.entity.TransactionType;
import com.sembako.inventori.ui.product.ProductViewModel;
import com.sembako.inventori.util.CurrencyUtils;


public class StockTransactionActivity extends AppCompatActivity {

    private ProductViewModel productViewModel;
    private TransactionViewModel transactionViewModel;

    
    private ImageView btnBack;
    private TextView tvProductName;
    private TextView tvStockStatus;
    private TextView tvCurrentStock;
    private TextView tvPurchasePrice;
    private TextView tvSellingPrice;
    private TextView tvTotalPrice;
    private TextInputEditText etQuantity;
    private MaterialButtonToggleGroup toggleTransactionType;
    private MaterialButton btnStockIn;
    private MaterialButton btnStockOut;
    private MaterialButton btnRecord;

    
    private Product currentProduct = null;

    
    private TransactionType currentType = TransactionType.IN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_transaction);

        
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        transactionViewModel = new ViewModelProvider(this).get(TransactionViewModel.class);

        
        initViews();

        
        loadProductData();

        
        setupToggle();

        
        setupQuantityListener();

        
        setupRecordButton();
    }

    
    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        tvProductName = findViewById(R.id.tv_product_name);
        tvStockStatus = findViewById(R.id.tv_stock_status);
        tvCurrentStock = findViewById(R.id.tv_current_stock);
        tvPurchasePrice = findViewById(R.id.tv_purchase_price);
        tvSellingPrice = findViewById(R.id.tv_selling_price);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        etQuantity = findViewById(R.id.et_quantity);
        toggleTransactionType = findViewById(R.id.toggle_transaction_type);
        btnStockIn = findViewById(R.id.btn_stock_in);
        btnStockOut = findViewById(R.id.btn_stock_out);
        btnRecord = findViewById(R.id.btn_record_transaction);

        
        btnBack.setOnClickListener(v -> finish());
    }

    
    private void loadProductData() {
        int productId = getIntent().getIntExtra("product_id", -1);

        if (productId == -1) {
            Toast.makeText(this, R.string.msg_select_product, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        productViewModel.getProductById(productId).observe(this, product -> {
            if (product != null) {
                currentProduct = product;
                updateProductInfo(product);
            }
        });
    }

    
    private void updateProductInfo(Product product) {
        tvProductName.setText(product.getProductName());
        tvCurrentStock.setText(String.valueOf(product.getCurrentStock()));
        tvPurchasePrice.setText("Rp " + CurrencyUtils.formatRupiahSimple(product.getPurchasePrice()));
        tvSellingPrice.setText("Rp " + CurrencyUtils.formatRupiahSimple(product.getSellingPrice()));

        if (product.getCurrentStock() <= product.getMinStockAlert()) {
            tvStockStatus.setText("LOW STOCK");
            tvStockStatus.setTextColor(ContextCompat.getColor(this, R.color.stock_low));
            tvStockStatus.setBackgroundResource(R.drawable.bg_badge_low);
        } else {
            tvStockStatus.setText("HEALTHY STOCK");
            tvStockStatus.setTextColor(ContextCompat.getColor(this, R.color.stock_ok));
            tvStockStatus.setBackgroundResource(R.drawable.bg_badge_healthy);
        }

        
        calculateTotal();
    }

    
    private void setupToggle() {
        toggleTransactionType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_stock_in) {
                    currentType = TransactionType.IN;
                    btnStockIn.setBackgroundColor(ContextCompat.getColor(this, R.color.surface));
                    btnStockIn.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                    btnStockIn.setIconTintResource(R.color.text_primary);
                    
                    btnStockOut.setBackgroundColor(Color.TRANSPARENT);
                    btnStockOut.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                    btnStockOut.setIconTintResource(R.color.text_secondary);
                } else if (checkedId == R.id.btn_stock_out) {
                    currentType = TransactionType.OUT;
                    btnStockOut.setBackgroundColor(ContextCompat.getColor(this, R.color.surface));
                    btnStockOut.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
                    btnStockOut.setIconTintResource(R.color.text_primary);
                    
                    btnStockIn.setBackgroundColor(Color.TRANSPARENT);
                    btnStockIn.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                    btnStockIn.setIconTintResource(R.color.text_secondary);
                }
                
                calculateTotal();
            }
        });
        
        
        btnStockIn.setBackgroundColor(ContextCompat.getColor(this, R.color.surface));
        btnStockIn.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        btnStockIn.setIconTintResource(R.color.text_primary);
        btnStockOut.setBackgroundColor(Color.TRANSPARENT);
        btnStockOut.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        btnStockOut.setIconTintResource(R.color.text_secondary);
    }

    
    private void setupQuantityListener() {
        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotal();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    
    private void calculateTotal() {
        if (currentProduct == null) return;

        String quantityStr = etQuantity.getText() != null
                ? etQuantity.getText().toString().trim() : "";

        if (quantityStr.isEmpty()) {
            tvTotalPrice.setText("Rp 0");
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityStr);
            double pricePerUnit = (currentType == TransactionType.IN)
                    ? currentProduct.getPurchasePrice()
                    : currentProduct.getSellingPrice();
            double total = quantity * pricePerUnit;
            tvTotalPrice.setText(CurrencyUtils.formatRupiahSimple(total));
        } catch (NumberFormatException e) {
            tvTotalPrice.setText("Rp 0");
        }
    }

    
    private void setupRecordButton() {
        btnRecord.setOnClickListener(v -> recordTransaction());
    }

    
    private void recordTransaction() {
        
        if (currentProduct == null) {
            Toast.makeText(this, R.string.msg_select_product, Toast.LENGTH_SHORT).show();
            return;
        }

        
        String quantityStr = etQuantity.getText() != null
                ? etQuantity.getText().toString().trim() : "";

        if (quantityStr.isEmpty()) {
            Toast.makeText(this, R.string.msg_enter_quantity, Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                Toast.makeText(this, R.string.msg_enter_quantity, Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.msg_enter_quantity, Toast.LENGTH_SHORT).show();
            return;
        }

        
        if (currentType == TransactionType.OUT && quantity > currentProduct.getCurrentStock()) {
            Toast.makeText(this, R.string.msg_insufficient_stock, Toast.LENGTH_SHORT).show();
            return;
        }

        
        double pricePerUnit = (currentType == TransactionType.IN)
                ? currentProduct.getPurchasePrice()
                : currentProduct.getSellingPrice();
        double totalPrice = quantity * pricePerUnit;

        
        Transaction transaction = new Transaction(
                currentProduct.getId(),
                currentType,
                quantity,
                System.currentTimeMillis(),
                totalPrice,
                currentProduct.getProductName()
        );

        
        transactionViewModel.recordTransaction(transaction);

        Toast.makeText(this, R.string.msg_transaction_recorded, Toast.LENGTH_SHORT).show();
        finish();
    }
}
