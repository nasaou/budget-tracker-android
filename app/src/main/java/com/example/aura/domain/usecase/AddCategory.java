package com.example.aura.domain.usecase;

import com.example.aura.domain.repository.CategoryRepository;

public class AddCategory {
    private final CategoryRepository categoryRepository;

    public AddCategory(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void execute(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name must not be empty.");
        }
        String normalized = name.trim();
        if (categoryRepository.exists(normalized)) {
            throw new IllegalStateException("Category already exists.");
        }
        categoryRepository.add(normalized);
    }
}
