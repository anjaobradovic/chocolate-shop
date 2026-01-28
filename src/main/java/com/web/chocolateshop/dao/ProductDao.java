package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductDao extends JpaRepository<Product, Long> {
    boolean existsByNameIgnoreCase(String name);
}
