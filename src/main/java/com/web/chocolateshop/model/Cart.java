package com.web.chocolateshop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

public class Cart implements Serializable {

    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public void add(Product product, int qty) {
        if (product == null || product.getId() == null) return;

        CartItem existing = items.get(product.getId());
        if (existing == null) {
            items.put(product.getId(), new CartItem(product, qty));
        } else {
            existing.setQuantity(existing.getQuantity() + qty);
        }
    }

    public void update(Long productId, int qty) {
        if (productId == null) return;

        CartItem it = items.get(productId);
        if (it == null) return;

        if (qty <= 0) {
            items.remove(productId);
        } else {
            it.setQuantity(qty);
        }
    }

    public void remove(Long productId) {
        if (productId != null) {
            items.remove(productId);
        }
    }

    public void clear() {
        items.clear();
    }

    public int getQty(Long productId) {
        if (productId == null) return 0;
        CartItem it = items.get(productId);
        return it == null ? 0 : it.getQuantity();
    }

    // 🔥 NOVO: BigDecimal total
    public BigDecimal getGrandTotal(LocalDate today) {
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem it : items.values()) {
            total = total.add(it.getTotal(today));
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }
}