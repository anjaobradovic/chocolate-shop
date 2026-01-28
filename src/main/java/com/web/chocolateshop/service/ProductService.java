package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Product;

import java.util.List;

public interface ProductService {
    List<Product> findAll();
    Product getById(Long id);
    Product create(Product product);
}
