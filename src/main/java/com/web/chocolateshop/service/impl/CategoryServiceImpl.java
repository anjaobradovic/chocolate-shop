package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.model.Category;
import com.web.chocolateshop.dao.CategoryDao;
import com.web.chocolateshop.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryDao categoryDao;

    public CategoryServiceImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Override
    public List<Category> findAll() {
        return categoryDao.findAll();
    }

    @Override
    public Category getById(Long id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));
    }

    @Override
    public Category create(Category category) {
        // prevent duplicates (simple)
        categoryDao.findByNameIgnoreCase(category.getName())
                .ifPresent(c -> {
                    throw new RuntimeException("Category already exists");
                });

        return categoryDao.save(category);
    }
}
