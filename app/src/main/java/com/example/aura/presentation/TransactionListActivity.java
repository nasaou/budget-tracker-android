package com.example.aura.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aura.AuraApplication;
import com.example.aura.R;
import com.example.aura.di.AppContainer;
import com.example.aura.domain.model.Transaction;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class TransactionListActivity extends AppCompatActivity {
    private AppContainer appContainer;
    private TransactionAdapter adapter;
    private RecyclerView recyclerView;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_transaction_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        appContainer = ((AuraApplication) getApplication()).getAppContainer();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView = findViewById(R.id.recycler_transactions);
        emptyText = findViewById(R.id.text_empty_transactions);

        adapter = new TransactionAdapter();
        adapter.setOnTransactionClickListener(this::openEditForm);
        adapter.setOnTransactionLongClickListener(this::confirmDelete);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        List<Transaction> transactions = appContainer.getTransactions.execute();
        adapter.submitList(transactions);

        boolean isEmpty = transactions.isEmpty();
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        emptyText.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private void openEditForm(Transaction transaction) {
        Intent intent = new Intent(this, AddTransactionActivity.class);
        intent.putExtra(AddTransactionActivity.EXTRA_TRANSACTION_ID, transaction.getId());
        startActivity(intent);
    }

    private void confirmDelete(Transaction transaction) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, transaction.getLabel()))
                .setNegativeButton(R.string.dialog_delete_cancel, null)
                .setPositiveButton(R.string.dialog_delete_confirm, (dialog, which) -> {
                    appContainer.deleteTransaction.execute(transaction.getId());
                    refreshList();
                })
                .show();
    }
}
