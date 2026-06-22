package com.sembako.inventori.ui.product;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.sembako.inventori.R;
import com.sembako.inventori.data.local.entity.Product;
import com.sembako.inventori.util.CurrencyUtils;


public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ProductViewHolder> {

    
    public interface OnProductClickListener {
        
        void onProductClick(Product product);

        
        void onStockClick(Product product);

        
        void onDeleteClick(Product product);
    }

    private final OnProductClickListener listener;

    
    
    

    
    private static final DiffUtil.ItemCallback<Product> DIFF_CALLBACK = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product oldItem, @NonNull Product newItem) {
            return oldItem.getProductName().equals(newItem.getProductName())
                    && oldItem.getCurrentStock() == newItem.getCurrentStock()
                    && oldItem.getSellingPrice() == newItem.getSellingPrice()
                    && oldItem.getBarcode().equals(newItem.getBarcode());
        }
    };

    
    
    

    public ProductAdapter(OnProductClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    
    
    

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = getItem(position);
        holder.bind(product, listener);
    }

    
    
    

    
    static class ProductViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvProductName;
        private final TextView tvCategory;
        private final TextView tvBarcode;
        private final TextView tvSellingPrice;
        private final TextView tvStock;
        private final TextView tvStockLabel;
        private final ImageView ivStockWarning;
        private final View stockIndicator;
        private final View btnEdit;
        private final View btnRecord;
        private final View btnDelete;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvBarcode = itemView.findViewById(R.id.tv_barcode);
            tvSellingPrice = itemView.findViewById(R.id.tv_selling_price);
            tvStock = itemView.findViewById(R.id.tv_stock);
            tvStockLabel = itemView.findViewById(R.id.tv_stock_label);
            ivStockWarning = itemView.findViewById(R.id.iv_stock_warning);
            stockIndicator = itemView.findViewById(R.id.stock_indicator);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnRecord = itemView.findViewById(R.id.btn_record);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        
        public void bind(Product product, OnProductClickListener listener) {
            Context context = itemView.getContext();

            tvProductName.setText(product.getProductName());
            tvCategory.setText(product.getCategory());
            tvBarcode.setText("SKU: " + product.getBarcode());
            tvSellingPrice.setText(CurrencyUtils.formatRupiahSimple(product.getSellingPrice()));
            tvStock.setText(String.valueOf(product.getCurrentStock()));

            
            if (product.isLowStock()) {
                
                tvStock.setTextColor(ContextCompat.getColor(context, R.color.stock_low));
                tvStockLabel.setTextColor(ContextCompat.getColor(context, R.color.stock_low));
                ivStockWarning.setVisibility(View.VISIBLE);
                stockIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.stock_low));
            } else {
                
                tvStock.setTextColor(ContextCompat.getColor(context, R.color.stock_ok));
                tvStockLabel.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
                ivStockWarning.setVisibility(View.GONE);
                stockIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.stock_ok));
            }

            
            btnEdit.setOnClickListener(v -> listener.onProductClick(product));

            
            btnRecord.setOnClickListener(v -> listener.onStockClick(product));

            
            btnDelete.setOnClickListener(v -> listener.onDeleteClick(product));
        }
    }
}
