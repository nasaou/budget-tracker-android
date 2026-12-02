package com.example.aura.domain.usecase;

import com.example.aura.domain.repository.CategoryRepository;

public class DeleteCategory {
    private final CategoryRepository categoryRepository;

    public DeleteCategory(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void execute(long categoryId) {
        categoryRepository.delete(categoryId);
    }
}
