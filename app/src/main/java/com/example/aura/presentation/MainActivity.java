package com.example.aura.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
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

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int RECENT_TRANSACTION_LIMIT = 5;

    private AppContainer appContainer;

    private View loginContainer;
    private View balanceContainer;
    private EditText usernameInput;
    private EditText passwordInput;
    private TextView loginErrorText;
    private TextView balanceText;
    private RecyclerView recentRecyclerView;
    private TextView emptyRecentText;
    private Button seeAllButton;
    private TransactionAdapter recentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()
            );
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        appContainer = ((AuraApplication) getApplication()).getAppContainer();

        loginContainer = findViewById(R.id.login_container);
        balanceContainer = findViewById(R.id.balance_container);
        usernameInput = findViewById(R.id.edit_username);
        passwordInput = findViewById(R.id.edit_password);
        loginErrorText = findViewById(R.id.text_login_error);
        balanceText = findViewById(R.id.text_balance);
        recentRecyclerView = findViewById(R.id.recycler_recent_transactions);
        emptyRecentText = findViewById(R.id.text_empty_recent);
        seeAllButton = findViewById(R.id.btn_see_all_transactions);

        recentAdapter = new TransactionAdapter();
        // Recent rows open the same form, so a mistake can be fixed straight from the dashboard.
        recentAdapter.setOnTransactionClickListener(this::openEditForm);
        recentRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        recentRecyclerView.setAdapter(recentAdapter);

        Button loginButton = findViewById(R.id.btn_login);
        Button addTransactionButton = findViewById(R.id.btn_add_transaction);
        Button viewTransactionsButton = findViewById(R.id.btn_view_transactions);
        Button viewSummaryButton = findViewById(R.id.btn_view_summary);
        Button manageCategoriesButton = findViewById(R.id.btn_manage_categories);
        Button accountButton = findViewById(R.id.btn_account);

        loginButton.setOnClickListener(v -> attemptLogin());

        addTransactionButton.setOnClickListener(v ->
                startActivity(new Intent(this, AddTransactionActivity.class)));

        viewTransactionsButton.setOnClickListener(v ->
                startActivity(new Intent(this, TransactionListActivity.class)));

        seeAllButton.setOnClickListener(v ->
                startActivity(new Intent(this, TransactionListActivity.class)));

        viewSummaryButton.setOnClickListener(v ->
                startActivity(new Intent(this, SummaryActivity.class)));

        manageCategoriesButton.setOnClickListener(v ->
                startActivity(new Intent(this, CategoriesActivity.class)));

        accountButton.setOnClickListener(v ->
                startActivity(new Intent(this, AccountActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderState();
    }

    private void attemptLogin() {
        String username = usernameInput.getText().toString();
        String password = passwordInput.getText().toString();

        if (username.trim().isEmpty() || password.isEmpty()) {
            loginErrorText.setText(R.string.error_empty_credentials);
            loginErrorText.setVisibility(View.VISIBLE);
            return;
        }

        boolean success = appContainer.login.execute(username, password);
        if (success) {
            loginErrorText.setVisibility(View.GONE);
            usernameInput.setText("");
            passwordInput.setText("");
            hideKeyboard();
            renderState();
        } else {
            loginErrorText.setText(R.string.error_invalid_credentials);
            loginErrorText.setVisibility(View.VISIBLE);
        }
    }

    private void renderState() {
        if (appContainer.isLoggedIn.execute()) {
            loginContainer.setVisibility(View.GONE);
            balanceContainer.setVisibility(View.VISIBLE);

            double balance = appContainer.getBalance.execute();
            balanceText.setText(CurrencyFormatter.formatBalance(balance));

            if (balance < -0.005) {
                balanceText.setTextColor(ContextCompat.getColor(this, R.color.expense_color));
            } else {
                balanceText.setTextColor(ContextCompat.getColor(this, R.color.income_color));
            }

            List<Transaction> recent = appContainer.getTransactions.executeRecent(RECENT_TRANSACTION_LIMIT);
            recentAdapter.submitList(recent);
            boolean hasRecent = !recent.isEmpty();
            recentRecyclerView.setVisibility(hasRecent ? View.VISIBLE : View.GONE);
            seeAllButton.setVisibility(hasRecent ? View.VISIBLE : View.GONE);
            emptyRecentText.setVisibility(hasRecent ? View.GONE : View.VISIBLE);
        } else {
            balanceContainer.setVisibility(View.GONE);
            loginContainer.setVisibility(View.VISIBLE);
        }
    }

    private void openEditForm(Transaction transaction) {
        Intent intent = new Intent(this, AddTransactionActivity.class);
        intent.putExtra(AddTransactionActivity.EXTRA_TRANSACTION_ID, transaction.getId());
        startActivity(intent);
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = getSystemService(InputMethodManager.class);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }
}
