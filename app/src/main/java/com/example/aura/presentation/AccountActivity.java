package com.example.aura.presentation;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.aura.AuraApplication;
import com.example.aura.R;
import com.example.aura.di.AppContainer;
import com.example.aura.domain.usecase.Login;
import com.google.android.material.appbar.MaterialToolbar;

public class AccountActivity extends AppCompatActivity {
    private AppContainer appContainer;
    private TextView transactionsCountText;
    private TextView categoriesCountText;
    private TextView balanceDetailText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_account);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        appContainer = ((AuraApplication) getApplication()).getAppContainer();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView usernameText = findViewById(R.id.text_account_username);
        usernameText.setText(getString(R.string.account_handle_format, Login.DEMO_USERNAME));

        transactionsCountText = findViewById(R.id.text_stat_transactions);
        categoriesCountText = findViewById(R.id.text_stat_categories);
        balanceDetailText = findViewById(R.id.text_detail_balance);

        Button logoutButton = findViewById(R.id.btn_logout);
        logoutButton.setOnClickListener(v -> {
            appContainer.logout.execute();
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        int transactionCount = appContainer.getTransactions.execute().size();
        int categoryCount = appContainer.getCategories.execute().size();
        double balance = appContainer.getBalance.execute();

        transactionsCountText.setText(String.valueOf(transactionCount));
        categoriesCountText.setText(String.valueOf(categoryCount));
        balanceDetailText.setText(CurrencyFormatter.formatBalance(balance));

        int balanceColor = balance < -0.005 ? R.color.expense_color : R.color.income_color;
        balanceDetailText.setTextColor(ContextCompat.getColor(this, balanceColor));
    }
}
