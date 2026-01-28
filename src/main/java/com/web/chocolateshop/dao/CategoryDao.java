package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryDao extends JpaRepository<Category, Long> {
    Optional<Category> findByNameIgnoreCase(String name);
}
