package com.example.aura.data.repository;

import com.example.aura.data.local.CategoryDao;
import com.example.aura.domain.model.Category;
import com.example.aura.domain.repository.CategoryRepository;

import java.util.List;

public class CategoryRepositoryImpl implements CategoryRepository {
    private final CategoryDao categoryDao;

    public CategoryRepositoryImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Override
    public List<Category> getAll() {
        return categoryDao.getAll();
    }

    @Override
    public boolean exists(String name) {
        return categoryDao.exists(name);
    }

    @Override
    public void add(String name) {
        categoryDao.insert(name);
    }

    @Override
    public void delete(long id) {
        categoryDao.deleteById(id);
    }
}
