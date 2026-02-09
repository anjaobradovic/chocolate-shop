package com.web.chocolateshop.spec;

import com.web.chocolateshop.model.Product;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecifications {

    public static Specification<Product> nameLike(String name) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Product> codeEquals(String code) {
        return (root, query, cb) -> cb.equal(cb.lower(root.get("code")), code.toLowerCase());
    }

    public static Specification<Product> categoryIdEquals(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Product> factoryNameLike(String factoryName) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("factory").get("name")), "%" + factoryName.toLowerCase() + "%");
    }

    public static Specification<Product> priceGte(Float min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), min);
    }

    public static Specification<Product> priceLte(Float max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), max);
    }

    public static Specification<Product> quantityGte(Integer minQty) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("quantity"), minQty);
    }
}
