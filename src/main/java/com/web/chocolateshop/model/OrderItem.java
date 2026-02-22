package com.web.chocolateshop.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    // cijena proizvoda (sa eventualnim popustom) bez personalizacije
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    // ✅ personalizacija
    @Column(name = "addon_names", length = 500)
    private String addonNames; // npr: "Lješnjak, Kokos"

    @Column(name = "packaging_name", length = 200)
    private String packagingName;

    @Column(name = "personal_message", length = 200)
    private String personalMessage;

    // base fee (admin definisao)
    @Column(name = "personalization_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal personalizationFee = BigDecimal.ZERO;

    // suma cijena dodataka (za 1 komad)
    @Column(name = "addons_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal addonsTotal = BigDecimal.ZERO;

    // total za stavku (qty * (unit_price + personalization_fee + addons_total))
    @Column(name = "line_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal = BigDecimal.ZERO;

    public OrderItem() {}

    public Long getId() { return id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public String getAddonNames() { return addonNames; }
    public void setAddonNames(String addonNames) { this.addonNames = addonNames; }

    public String getPackagingName() { return packagingName; }
    public void setPackagingName(String packagingName) { this.packagingName = packagingName; }

    public String getPersonalMessage() { return personalMessage; }
    public void setPersonalMessage(String personalMessage) { this.personalMessage = personalMessage; }

    public BigDecimal getPersonalizationFee() { return personalizationFee; }
    public void setPersonalizationFee(BigDecimal personalizationFee) { this.personalizationFee = personalizationFee; }

    public BigDecimal getAddonsTotal() { return addonsTotal; }
    public void setAddonsTotal(BigDecimal addonsTotal) { this.addonsTotal = addonsTotal; }

    public BigDecimal getLineTotal() { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
}