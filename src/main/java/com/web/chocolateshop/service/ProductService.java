package com.web.chocolateshop.service;

import com.web.chocolateshop.dto.ProductSearchCriteria;
import com.web.chocolateshop.model.Product;

import java.time.LocalDate;
import java.util.List;

public interface ProductService {

    List<Product> findAll();

    Product getById(Long id);

    Product getByIdWithCategoryAndFactory(Long id);

    // CREATE
    Product create(Product product);

    Product update(Long id, Product data);

    void deleteIfNotPurchased(Long id);

    // Home + search
    List<Product> findActiveDiscountProducts(LocalDate today);

    List<Product> search(ProductSearchCriteria c, boolean isAdmin);

    // Admin akcije
    Product setDiscount(Long productId, int percent, LocalDate until);

    Product clearDiscount(Long productId);

    // sort (inicijalne akcije)
    List<Product> sortInMemory(List<Product> list,
                               ProductSearchCriteria criteria,
                               boolean isAdmin);
}