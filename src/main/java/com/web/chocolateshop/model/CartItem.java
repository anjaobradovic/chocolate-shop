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

    private Long productSetId;
    private String setName;
    private Integer setRows;
    private Integer setCols;
    private BigDecimal setUnitPrice = BigDecimal.ZERO;

    private String addonsText;
    private String packagingText;
    private String personalMessage;

    private BigDecimal personalizationBase = BigDecimal.ZERO;
    private BigDecimal addonsTotal = BigDecimal.ZERO;

    public CartItem() {}

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = Math.max(1, quantity);
    }

    public String getLineId() { return lineId; }
    public void setLineId(String lineId) {
        if (lineId != null && !lineId.isBlank()) this.lineId = lineId.trim();
    }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Long getProductId() { return product != null ? product.getId() : null; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }

    public Long getProductSetId() { return productSetId; }
    public void setProductSetId(Long productSetId) { this.productSetId = productSetId; }

    public boolean isSetItem() { return productSetId != null; }

    public String getSetName() { return setName; }
    public void setSetName(String setName) { this.setName = norm(setName, 120); }

    public Integer getSetRows() { return setRows; }
    public void setSetRows(Integer setRows) { this.setRows = setRows; }

    public Integer getSetCols() { return setCols; }
    public void setSetCols(Integer setCols) { this.setCols = setCols; }

    public BigDecimal getSetUnitPrice() { return setUnitPrice; }
    public void setSetUnitPrice(BigDecimal setUnitPrice) { this.setUnitPrice = scale2(setUnitPrice); }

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

    public BigDecimal getPersonalizationFee() { return getPersonalizationBase(); }
    public void setPersonalizationFee(BigDecimal fee) { setPersonalizationBase(fee); }

    public String getAddonNames() { return getAddonsText(); }
    public void setAddonNames(String addonNames) { setAddonsText(addonNames); }

    public String getPackagingName() { return getPackagingText(); }
    public void setPackagingName(String packagingName) { setPackagingText(packagingName); }

    public boolean isPersonalized() {
        return (addonsText != null && !addonsText.isBlank())
                || (packagingText != null && !packagingText.isBlank())
                || (personalMessage != null && !personalMessage.isBlank())
                || scale2(personalizationBase).compareTo(BigDecimal.ZERO) > 0
                || scale2(addonsTotal).compareTo(BigDecimal.ZERO) > 0;
    }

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

    public BigDecimal getBaseUnit(LocalDate today) {
        if (isSetItem()) return scale2(setUnitPrice);
        if (product == null) return scale2(BigDecimal.ZERO);
        return scale2(product.getDiscountedPrice(today));
    }

    public BigDecimal getExtraUnit() {
        if (isSetItem()) return scale2(BigDecimal.ZERO);
        return scale2(scale2(personalizationBase).add(scale2(addonsTotal)));
    }

    public BigDecimal getUnitPrice(LocalDate today) {
        if (isSetItem()) return scale2(setUnitPrice);
        return scale2(getBaseUnit(today).add(getExtraUnit()));
    }

    public BigDecimal getTotal(LocalDate today) {
        if (isSetItem()) return scale2(scale2(setUnitPrice).multiply(BigDecimal.valueOf(quantity)));
        return scale2(getUnitPrice(today).multiply(BigDecimal.valueOf(quantity)));
    }
}