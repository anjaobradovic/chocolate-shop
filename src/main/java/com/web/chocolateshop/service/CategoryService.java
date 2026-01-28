package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Category;

import java.util.List;

public interface CategoryService {
    List<Category> findAll();
    Category getById(Long id);
    Category create(Category category);
}
