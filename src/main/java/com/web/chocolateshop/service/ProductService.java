package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.dto.ProductSearchCriteria;

import java.time.LocalDate;
import java.util.List;

public interface ProductService {
    List<Product> findAll();
    Product getById(Long id);
    Product create(Product product);

    // Home + search
    List<Product> findActiveDiscountProducts(LocalDate today);
    List<Product> search(ProductSearchCriteria c, boolean isAdmin);

    // Admin akcije
    Product setDiscount(Long productId, int percent, LocalDate until);
    Product clearDiscount(Long productId);
    //sort
    List<Product> sortInMemory(List<Product> list,
                               ProductSearchCriteria criteria,
                               boolean isAdmin);
    Product getByIdWithCategoryAndFactory(Long id);
}
