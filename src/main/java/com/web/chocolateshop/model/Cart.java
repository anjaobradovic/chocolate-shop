package com.web.chocolateshop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

public class Cart implements Serializable {

    // ✅ ključ je lineId (jer jedna stavka može biti isti proizvod, ali druga personalizacija)
    private final Map<String, CartItem> items = new LinkedHashMap<>();

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items.values());
    }

    // =========================
    // ADD SIMPLE (bez personalizacije)
    // =========================
    public void addSimple(Product product, int qty) {
        if (product == null || product.getId() == null) return;
        qty = Math.max(1, qty);

        // ✅ za "simple" proizvode možemo spajati po productId (da se povećava qty u istoj liniji)
        CartItem existing = findSimpleLineByProductId(product.getId());

        if (existing == null) {
            CartItem it = new CartItem(product, qty);
            // personal fields ostaju null/0
            items.put(it.getLineId(), it);
        } else {
            existing.setQuantity(existing.getQuantity() + qty);
        }
    }

    private CartItem findSimpleLineByProductId(Long productId) {
        if (productId == null) return null;
        for (CartItem it : items.values()) {
            if (it.getProductId() == null) continue;

            boolean sameProduct = productId.equals(it.getProductId());

            // ✅ "simple" = nema nikakvu personalizaciju
            boolean isSimple =
                    (it.getAddonsText() == null || it.getAddonsText().isBlank())
                            && (it.getPackagingText() == null || it.getPackagingText().isBlank())
                            && (it.getPersonalMessage() == null || it.getPersonalMessage().isBlank())
                            && (it.getPersonalizationBase() == null || it.getPersonalizationBase().compareTo(BigDecimal.ZERO) == 0)
                            && (it.getAddonsTotal() == null || it.getAddonsTotal().compareTo(BigDecimal.ZERO) == 0);

            if (sameProduct && isSimple) return it;
        }
        return null;
    }

    // =========================
    // ADD PERSONALIZED (uvijek nova linija)
    // =========================
    public void addPersonalized(Product product,
                                int qty,
                                String addonsText,
                                String packagingText,
                                String personalMessage,
                                BigDecimal personalizationBase,
                                BigDecimal addonsTotal) {

        if (product == null || product.getId() == null) return;
        qty = Math.max(1, qty);

        CartItem it = new CartItem(product, qty);
        it.setAddonsText(trimToNull(addonsText));
        it.setPackagingText(trimToNull(packagingText));
        it.setPersonalMessage(trimToNull(personalMessage));
        it.setPersonalizationBase(scale2(personalizationBase));
        it.setAddonsTotal(scale2(addonsTotal));

        // ✅ personalizovana stavka se NE spaja – uvijek novi lineId
        items.put(it.getLineId(), it);
    }

    private String trimToNull(String s) {
        if (s == null) return null;
        s = s.trim();
        return s.isEmpty() ? null : s;
    }

    private static BigDecimal scale2(BigDecimal x) {
        if (x == null) x = BigDecimal.ZERO;
        return x.setScale(2, RoundingMode.HALF_UP);
    }

    // =========================
    // UPDATE / REMOVE by lineId
    // =========================
    public void update(String lineId, int qty) {
        if (lineId == null) return;
        CartItem it = items.get(lineId);
        if (it == null) return;

        if (qty <= 0) {
            items.remove(lineId);
        } else {
            it.setQuantity(qty);
        }
    }

    public void remove(String lineId) {
        if (lineId != null) items.remove(lineId);
    }

    public void clear() {
        items.clear();
    }

    // =========================
    // TOTAL
    // =========================
    public BigDecimal getGrandTotal(LocalDate today) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem it : items.values()) {
            total = total.add(it.getTotal(today));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public void addSet(Long productSetId, String name, int rows, int cols, BigDecimal total) {
        CartItem it = new CartItem(null, 1);
        it.setProductSetId(productSetId);
        it.setSetName(name);
        it.setSetRows(rows);
        it.setSetCols(cols);
        it.setSetUnitPrice(total);
        items.put(it.getLineId(), it);
    }
}