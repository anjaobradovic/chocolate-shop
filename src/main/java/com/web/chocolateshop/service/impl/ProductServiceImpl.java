package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.dao.ProductDao;
import com.web.chocolateshop.service.ProductService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductDao productDao;

    public ProductServiceImpl(ProductDao productDao) {
        this.productDao = productDao;
    }

    @Override
    public List<Product> findAll() {
        return productDao.findAll();
    }

    @Override
    public Product getById(Long id) {
        return productDao.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    @Override
    public Product create(Product product) {
        if (productDao.existsByNameIgnoreCase(product.getName())) {
            throw new RuntimeException("Product with same name already exists");
        }
        return productDao.save(product);
    }
}
