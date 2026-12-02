package com.example.aura.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.aura.AuraApplication;
import com.example.aura.R;
import com.example.aura.di.AppContainer;
import com.example.aura.domain.model.Category;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.Map;

public class SummaryActivity extends AppCompatActivity {
    private AppContainer appContainer;
    private View summaryContainer;
    private LinearLayout categoryListContainer;
    private TextView totalExpensesText;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_summary);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        appContainer = ((AuraApplication) getApplication()).getAppContainer();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        summaryContainer = findViewById(R.id.container_summary);
        categoryListContainer = findViewById(R.id.list_category_totals);
        totalExpensesText = findViewById(R.id.text_total_expenses);
        emptyText = findViewById(R.id.text_empty_summary);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Map<Category, Double> totals = appContainer.getCategoryTotals.execute();

        if (totals.isEmpty()) {
            summaryContainer.setVisibility(View.GONE);
            emptyText.setVisibility(View.VISIBLE);
            return;
        }

        summaryContainer.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);
        categoryListContainer.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        double grandTotal = 0.0;
        for (Map.Entry<Category, Double> entry : totals.entrySet()) {
            View row = inflater.inflate(R.layout.item_category_total, categoryListContainer, false);
            TextView nameText = row.findViewById(R.id.text_category_name);
            TextView totalText = row.findViewById(R.id.text_category_total);

            nameText.setText(entry.getKey().getDisplayName());
            totalText.setText(CurrencyFormatter.formatPositive(entry.getValue()));
            categoryListContainer.addView(row);

            grandTotal += entry.getValue();
        }

        totalExpensesText.setText(getString(
                R.string.summary_total_expenses,
                CurrencyFormatter.formatPositive(grandTotal)
        ));
    }
}
