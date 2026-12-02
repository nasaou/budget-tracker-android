package com.example.aura.domain.repository;

import com.example.aura.domain.model.Category;

import java.util.List;

public interface CategoryRepository {
    List<Category> getAll();

    boolean exists(String name);

    void add(String name);

    void delete(long id);
}
