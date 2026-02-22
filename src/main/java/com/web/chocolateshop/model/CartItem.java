package com.web.chocolateshop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class CartItem implements Serializable {

    private Product product;
    private int quantity;

    public CartItem() {}

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = Math.max(1, quantity);
    }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Long getProductId() {
        return product != null ? product.getId() : null;
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }

    // ===== Money helpers =====
    private static BigDecimal bd(Object v) {
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal b) return b;
        return new BigDecimal(v.toString());
    }

    private static BigDecimal scale2(BigDecimal x) {
        return x.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Jedinična cijena na datum "today" (primjenjuje popust ako je aktivan).
     */
    public BigDecimal getUnitPrice(LocalDate today) {
        if (product == null) return BigDecimal.ZERO;

        BigDecimal base = bd(product.getPrice()); // Product.getPrice() je BigDecimal
        if (today == null) return scale2(base);

        if (product.isDiscountActive(today) && product.getDiscountPercent() != null) {
            // price * (100 - percent) / 100
            BigDecimal percent = BigDecimal.valueOf(product.getDiscountPercent()); // Integer -> BigDecimal
            BigDecimal multiplier = BigDecimal.valueOf(100).subtract(percent)
                    .divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);

            return scale2(base.multiply(multiplier));
        }

        return scale2(base);
    }

    public BigDecimal getTotal(LocalDate today) {
        return scale2(getUnitPrice(today).multiply(BigDecimal.valueOf(quantity)));
    }
}