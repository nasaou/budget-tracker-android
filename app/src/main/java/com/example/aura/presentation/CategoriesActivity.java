package com.example.aura.presentation;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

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
import com.example.aura.domain.model.Category;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

public class CategoriesActivity extends AppCompatActivity {
    private AppContainer appContainer;
    private EditText categoryInput;
    private TextView errorText;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_categories);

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

        categoryInput = findViewById(R.id.edit_category_name);
        errorText = findViewById(R.id.text_category_error);
        Button addButton = findViewById(R.id.btn_add_category);
        RecyclerView recyclerView = findViewById(R.id.recycler_categories);

        adapter = new CategoryAdapter(category -> {
            appContainer.deleteCategory.execute(category.getId());
            refreshCategories();
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> addCategory());
        categoryInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addCategory();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCategories();
    }

    private void addCategory() {
        String name = categoryInput.getText().toString().trim();
        if (name.isEmpty()) {
            showError(R.string.error_empty_category);
            return;
        }
        try {
            appContainer.addCategory.execute(name);
            errorText.setVisibility(View.GONE);
            categoryInput.setText("");
            refreshCategories();
        } catch (IllegalStateException e) {
            showError(R.string.error_duplicate_category);
        } catch (IllegalArgumentException e) {
            showError(R.string.error_empty_category);
        }
    }

    private void refreshCategories() {
        List<Category> categories = appContainer.getCategories.execute();
        adapter.submitList(categories);
    }

    private void showError(int messageResId) {
        errorText.setText(messageResId);
        errorText.setVisibility(View.VISIBLE);
    }
}
