package com.example.aura.presentation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aura.R;
import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.model.TransactionType;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {
    /** Tapping a row: used by the list screen to open the edit form. */
    public interface OnTransactionClickListener {
        void onTransactionClick(Transaction transaction);
    }

    /** Holding a row: used by the list screen to ask before deleting. */
    public interface OnTransactionLongClickListener {
        void onTransactionLongClick(Transaction transaction);
    }

    private final List<Transaction> items = new ArrayList<>();
    private OnTransactionClickListener clickListener;
    private OnTransactionLongClickListener longClickListener;

    public void setOnTransactionClickListener(OnTransactionClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnTransactionLongClickListener(OnTransactionLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void submitList(List<Transaction> transactions) {
        items.clear();
        items.addAll(transactions);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = items.get(position);
        holder.labelText.setText(transaction.getLabel());
        holder.categoryText.setText(transaction.getCategory().getDisplayName());
        holder.amountText.setText(CurrencyFormatter.formatSignedAmount(
                transaction.getAmount(),
                transaction.getType()
        ));

        int colorRes = transaction.getType() == TransactionType.INCOME
                ? R.color.income_color
                : R.color.expense_color;
        holder.amountText.setTextColor(
                ContextCompat.getColor(holder.itemView.getContext(), colorRes)
        );

        holder.itemView.setOnClickListener(clickListener == null
                ? null
                : v -> clickListener.onTransactionClick(transaction));
        holder.itemView.setOnLongClickListener(longClickListener == null
                ? null
                : v -> {
                    longClickListener.onTransactionLongClick(transaction);
                    return true;
                });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView labelText;
        final TextView categoryText;
        final TextView amountText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            labelText = itemView.findViewById(R.id.text_transaction_label);
            categoryText = itemView.findViewById(R.id.text_transaction_category);
            amountText = itemView.findViewById(R.id.text_transaction_amount);
        }
    }
}
