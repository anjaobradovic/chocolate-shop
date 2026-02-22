package com.web.chocolateshop.model;

import java.io.Serializable;
import java.time.LocalDate;

public class CartItem implements Serializable {

    private Product product;
    private int quantity;

    public CartItem() {}

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = Math.max(1, quantity);
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Long getProductId() {
        return product != null ? product.getId() : null;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(1, quantity);
    }

    public double getUnitPrice(LocalDate today) {
        if (product == null) return 0.0;

        if (product.isDiscountActive(today) && product.getDiscountPercent() != null) {
            double base = product.getPrice();
            double p = product.getDiscountPercent();
            return base * (1 - (p / 100.0));
        }

        return product.getPrice();
    }

    public double getTotal(LocalDate today) {
        return getUnitPrice(today) * quantity;
    }
}
