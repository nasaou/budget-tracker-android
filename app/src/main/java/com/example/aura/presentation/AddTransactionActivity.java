package com.example.aura.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.aura.AuraApplication;
import com.example.aura.R;
import com.example.aura.di.AppContainer;
import com.example.aura.domain.model.Category;
import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.model.TransactionType;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

/**
 * One form for both jobs: it adds a new transaction, and when it is started with
 * {@link #EXTRA_TRANSACTION_ID} it opens the same form pre-filled and saves the edit
 * to that existing row instead of adding another one.
 */
public class AddTransactionActivity extends AppCompatActivity {
    public static final String EXTRA_TRANSACTION_ID = "extra_transaction_id";

    private AppContainer appContainer;

    private ScrollView scrollForm;
    private RadioGroup typeGroup;
    private EditText amountInput;
    private EditText labelInput;
    private Spinner categorySpinner;
    private TextView errorText;
    private View floatingNumpad;
    private Button saveButton;

    /** The row being edited, or null when this form is adding a new transaction. */
    private Transaction editingTransaction;
    /** Category to select on the next category load, used to pre-fill an edit. */
    private Category pendingCategorySelection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_transaction);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()
            );
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        appContainer = ((AuraApplication) getApplication()).getAppContainer();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        scrollForm = findViewById(R.id.scroll_form);
        typeGroup = findViewById(R.id.radio_group_type);
        amountInput = findViewById(R.id.edit_amount);
        labelInput = findViewById(R.id.edit_label);
        categorySpinner = findViewById(R.id.spinner_category);
        errorText = findViewById(R.id.text_form_error);
        floatingNumpad = findViewById(R.id.card_floating_numpad);
        saveButton = findViewById(R.id.btn_save);

        Button manageCategoriesButton = findViewById(R.id.btn_manage_categories_inline);

        setupFloatingNumpad();

        manageCategoriesButton.setOnClickListener(v -> {
            hideFloatingNumpad();
            startActivity(new Intent(this, CategoriesActivity.class));
        });

        saveButton.setOnClickListener(v -> saveTransaction());

        applyEditingState(toolbar);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (floatingNumpad.getVisibility() == View.VISIBLE) {
                    hideFloatingNumpad();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
    }

    /**
     * Fills the form from the stored row when the screen was opened to edit one.
     * A row that is gone (deleted from another screen) closes the form instead of
     * showing an empty edit form.
     */
    private void applyEditingState(MaterialToolbar toolbar) {
        long transactionId = getIntent().getLongExtra(EXTRA_TRANSACTION_ID, 0L);
        if (transactionId <= 0L) {
            return;
        }

        editingTransaction = appContainer.getTransactionById.execute(transactionId);
        if (editingTransaction == null) {
            finish();
            return;
        }

        toolbar.setTitle(R.string.title_edit_transaction);
        saveButton.setText(R.string.btn_update);

        typeGroup.check(editingTransaction.getType() == TransactionType.INCOME
                ? R.id.radio_income
                : R.id.radio_expense);
        setAmountText(amountForInput(editingTransaction.getAmount()));
        labelInput.setText(editingTransaction.getLabel());
        pendingCategorySelection = editingTransaction.getCategory();
    }

    private void loadCategories() {
        Category previousSelection = pendingCategorySelection != null
                ? pendingCategorySelection
                : (Category) categorySpinner.getSelectedItem();
        List<Category> categories = appContainer.getCategories.execute();

        ArrayAdapter<Category> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        if (previousSelection != null) {
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).equals(previousSelection)) {
                    categorySpinner.setSelection(i);
                    break;
                }
            }
        }
        // The pre-filled choice has been applied; later reloads follow what the user picked.
        pendingCategorySelection = null;
    }

    private static String amountForInput(double amount) {
        if (!Double.isInfinite(amount) && amount == Math.rint(amount)) {
            return String.valueOf((long) amount);
        }
        return String.valueOf(amount);
    }

    private void setupFloatingNumpad() {
        amountInput.setShowSoftInputOnFocus(false);
        amountInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                hideSystemKeyboard();
                showFloatingNumpad();
            }
        });
        amountInput.setOnClickListener(v -> {
            hideSystemKeyboard();
            showFloatingNumpad();
        });

        labelInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                hideFloatingNumpad();
            }
        });
        labelInput.setOnClickListener(v -> hideFloatingNumpad());

        int[] digitButtonIds = {
                R.id.numpad_0, R.id.numpad_1, R.id.numpad_2, R.id.numpad_3, R.id.numpad_4,
                R.id.numpad_5, R.id.numpad_6, R.id.numpad_7, R.id.numpad_8, R.id.numpad_9
        };
        for (int i = 0; i < digitButtonIds.length; i++) {
            final String digit = String.valueOf(i);
            findViewById(digitButtonIds[i]).setOnClickListener(v -> appendDigit(digit));
        }

        findViewById(R.id.numpad_dot).setOnClickListener(v -> appendDot());
        findViewById(R.id.numpad_backspace).setOnClickListener(v -> backspaceAmount());
        findViewById(R.id.numpad_clear).setOnClickListener(v -> setAmountText(""));
        findViewById(R.id.numpad_done).setOnClickListener(v -> hideFloatingNumpad());
    }

    private void appendDigit(String digit) {
        String current = amountInput.getText().toString();
        int dotIndex = current.indexOf('.');
        if (dotIndex >= 0 && current.length() - dotIndex - 1 >= 2) {
            return;
        }
        if ("0".equals(current)) {
            setAmountText(digit);
            return;
        }
        setAmountText(current + digit);
    }

    private void appendDot() {
        String current = amountInput.getText().toString();
        if (current.contains(".")) {
            return;
        }
        if (current.isEmpty()) {
            setAmountText("0.");
        } else {
            setAmountText(current + ".");
        }
    }

    private void backspaceAmount() {
        String current = amountInput.getText().toString();
        if (!current.isEmpty()) {
            setAmountText(current.substring(0, current.length() - 1));
        }
    }

    private void setAmountText(String value) {
        amountInput.setText(value);
        amountInput.setSelection(value.length());
    }

    private void showFloatingNumpad() {
        floatingNumpad.setVisibility(View.VISIBLE);
        floatingNumpad.post(() -> {
            int bottomPad = floatingNumpad.getHeight() + 24;
            scrollForm.setPadding(0, 0, 0, bottomPad);
        });
    }

    private void hideFloatingNumpad() {
        floatingNumpad.setVisibility(View.GONE);
        scrollForm.setPadding(0, 0, 0, 0);
    }

    private void hideSystemKeyboard() {
        View target = getCurrentFocus() != null ? getCurrentFocus() : amountInput;
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null) {
            imm.hideSoftInputFromWindow(target.getWindowToken(), 0);
        }
    }

    private void saveTransaction() {
        String amountText = amountInput.getText().toString().trim();
        String labelText = labelInput.getText().toString().trim();

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            showError(R.string.error_invalid_amount);
            return;
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            showError(R.string.error_invalid_amount);
            return;
        }

        if (labelText.isEmpty()) {
            showError(R.string.error_empty_label);
            return;
        }

        TransactionType type = typeGroup.getCheckedRadioButtonId() == R.id.radio_income
                ? TransactionType.INCOME
                : TransactionType.EXPENSE;
        Category category = (Category) categorySpinner.getSelectedItem();
        if (category == null) {
            category = Category.OTHER;
        }

        errorText.setVisibility(View.GONE);

        if (editingTransaction == null) {
            appContainer.addTransaction.execute(amount, labelText, category, type);
        } else {
            // Keep the stored id and timestamp: the edit changes the row in place and does
            // not move it in the list.
            Transaction updated = new Transaction(
                    editingTransaction.getId(),
                    amount,
                    labelText,
                    category,
                    type,
                    editingTransaction.getTimestamp()
            );
            try {
                appContainer.updateTransaction.execute(updated);
            } catch (IllegalStateException e) {
                // The row was deleted while this form was open.
                showError(R.string.error_transaction_missing);
                return;
            }
        }
        finish();
    }

    private void showError(int messageResId) {
        errorText.setText(messageResId);
        errorText.setVisibility(View.VISIBLE);
    }
}
