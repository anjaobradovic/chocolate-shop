package com.web.chocolateshop.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

public class CartItem implements Serializable {

    private String lineId = UUID.randomUUID().toString();

    private Product product;
    private int quantity;

    // personalizacija (snapshot u trenutku dodavanja)
    private String addonsText;           // npr "Lešnik, Karamela"
    private String packagingText;        // npr "Poklon kutija"
    private String personalMessage;      // slobodan tekst

    private BigDecimal personalizationBase = BigDecimal.ZERO; // admin-defined (base fee po komadu)
    private BigDecimal addonsTotal = BigDecimal.ZERO;         // suma cijena dodataka po komadu

    public CartItem() {}

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = Math.max(1, quantity);
    }

    // ========= ID =========
    public String getLineId() { return lineId; }
    public void setLineId(String lineId) {
        if (lineId != null && !lineId.isBlank()) this.lineId = lineId.trim();
    }

    // ========= product/qty =========
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Long getProductId() { return product != null ? product.getId() : null; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }

    // ========= personalizacija (tvoja imena) =========
    public String getAddonsText() { return addonsText; }
    public void setAddonsText(String addonsText) { this.addonsText = norm(addonsText, 500); }

    public String getPackagingText() { return packagingText; }
    public void setPackagingText(String packagingText) { this.packagingText = norm(packagingText, 200); }

    public String getPersonalMessage() { return personalMessage; }
    public void setPersonalMessage(String personalMessage) { this.personalMessage = norm(personalMessage, 200); }

    public BigDecimal getPersonalizationBase() { return personalizationBase; }
    public void setPersonalizationBase(BigDecimal personalizationBase) {
        this.personalizationBase = scale2(personalizationBase);
    }

    public BigDecimal getAddonsTotal() { return addonsTotal; }
    public void setAddonsTotal(BigDecimal addonsTotal) {
        this.addonsTotal = scale2(addonsTotal);
    }

    // ========= ALIAS GETTERS (da OrderServiceImpl radi bez greške) =========
    // OrderServiceImpl traži getPersonalizationFee()
    public BigDecimal getPersonalizationFee() {
        return getPersonalizationBase();
    }
    public void setPersonalizationFee(BigDecimal fee) {
        setPersonalizationBase(fee);
    }

    // OrderItem očekuje "names"
    public String getAddonNames() { return getAddonsText(); }
    public void setAddonNames(String addonNames) { setAddonsText(addonNames); }

    public String getPackagingName() { return getPackagingText(); }
    public void setPackagingName(String packagingName) { setPackagingText(packagingName); }

    // (ovo već postoji kao getPersonalMessage)

    public boolean isPersonalized() {
        return (addonsText != null && !addonsText.isBlank())
                || (packagingText != null && !packagingText.isBlank())
                || (personalMessage != null && !personalMessage.isBlank())
                || scale2(personalizationBase).compareTo(BigDecimal.ZERO) > 0
                || scale2(addonsTotal).compareTo(BigDecimal.ZERO) > 0;
    }

    // ========= price helpers =========
    private static BigDecimal scale2(BigDecimal x) {
        if (x == null) x = BigDecimal.ZERO;
        return x.setScale(2, RoundingMode.HALF_UP);
    }

    private static String norm(String s, int maxLen) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;
        if (s.length() > maxLen) s = s.substring(0, maxLen);
        return s;
    }

    // base cijena (sa popustom)
    public BigDecimal getBaseUnit(LocalDate today) {
        if (product == null) return scale2(BigDecimal.ZERO);
        return scale2(product.getDiscountedPrice(today));
    }

    // extras po komadu
    public BigDecimal getExtraUnit() {
        return scale2(scale2(personalizationBase).add(scale2(addonsTotal)));
    }

    // ✅ final unit price (proizvod + personalizacija)
    public BigDecimal getUnitPrice(LocalDate today) {
        return scale2(getBaseUnit(today).add(getExtraUnit()));
    }

    // ✅ final total
    public BigDecimal getTotal(LocalDate today) {
        return scale2(getUnitPrice(today).multiply(BigDecimal.valueOf(quantity)));
    }
}