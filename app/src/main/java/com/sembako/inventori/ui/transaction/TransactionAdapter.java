package com.sembako.inventori.ui.transaction;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.sembako.inventori.R;
import com.sembako.inventori.data.local.entity.Transaction;
import com.sembako.inventori.data.local.entity.TransactionType;
import com.sembako.inventori.util.CurrencyUtils;


public class TransactionAdapter extends ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder> {

    
    
    

    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Transaction>() {
                @Override
                public boolean areItemsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
                    return oldItem.getQuantity() == newItem.getQuantity()
                            && oldItem.getTotalPrice() == newItem.getTotalPrice()
                            && oldItem.getTimestamp() == newItem.getTimestamp();
                }
            };

    
    
    

    public TransactionAdapter() {
        super(DIFF_CALLBACK);
    }

    
    
    

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    
    
    

    
    static class TransactionViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvProductName;
        private final TextView tvTransactionType;
        private final TextView tvQuantity;
        private final TextView tvTotalPrice;
        private final TextView tvDate;
        private final View typeBadge;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tv_transaction_product_name);
            tvTransactionType = itemView.findViewById(R.id.tv_transaction_type);
            tvQuantity = itemView.findViewById(R.id.tv_transaction_quantity);
            tvTotalPrice = itemView.findViewById(R.id.tv_transaction_total);
            tvDate = itemView.findViewById(R.id.tv_transaction_date);
            typeBadge = itemView.findViewById(R.id.view_type_badge);
        }

        
        public void bind(Transaction transaction) {
            Context context = itemView.getContext();

            tvProductName.setText(transaction.getProductName());
            tvQuantity.setText(String.valueOf(transaction.getQuantity()) + " pcs");
            tvTotalPrice.setText(CurrencyUtils.formatRupiahSimple(transaction.getTotalPrice()));
            tvDate.setText(CurrencyUtils.formatDate(transaction.getTimestamp()));

            if (transaction.getType() == TransactionType.IN) {
                
                tvTransactionType.setText("MASUK");
                tvTransactionType.setTextColor(ContextCompat.getColor(context, R.color.stock_in));
                typeBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.stock_in));
                tvTotalPrice.setTextColor(ContextCompat.getColor(context, R.color.stock_in));
            } else {
                
                tvTransactionType.setText("KELUAR");
                tvTransactionType.setTextColor(ContextCompat.getColor(context, R.color.stock_out));
                typeBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.stock_out));
                tvTotalPrice.setTextColor(ContextCompat.getColor(context, R.color.stock_out));
            }
        }
    }
}
