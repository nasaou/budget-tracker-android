package com.example.aura.domain.usecase;

import com.example.aura.domain.model.Category;
import com.example.aura.domain.repository.CategoryRepository;

import java.util.List;

public class GetCategories {
    private final CategoryRepository categoryRepository;

    public GetCategories(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> execute() {
        return categoryRepository.getAll();
    }
}
