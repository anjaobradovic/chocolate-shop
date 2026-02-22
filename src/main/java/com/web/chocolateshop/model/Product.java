package com.web.chocolateshop.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Admin pretraga po jedinstvenoj oznaci
    @Column(unique = true, length = 60)
    private String code;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false, length = 2000)
    private String description;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    // ✅ RSD price as BigDecimal (safe for money)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(nullable = false, length = 500)
    private String imageUrl;

    @Column(nullable = false)
    private int quantity;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // ===== Akcija / popust =====
    @Column(name = "discount_percent")
    private Integer discountPercent; // 1..100, nullable

    @Column(name = "discount_until")
    private LocalDate discountUntil; // nullable

    public Product() {}

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Factory getFactory() { return factory; }
    public void setFactory(Factory factory) { this.factory = factory; }

    public BigDecimal getPrice() { return price; }

    public void setPrice(BigDecimal price) {
        if (price == null) {
            this.price = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            return;
        }
        this.price = price.setScale(2, RoundingMode.HALF_UP);
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Integer getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(Integer discountPercent) { this.discountPercent = discountPercent; }

    public LocalDate getDiscountUntil() { return discountUntil; }
    public void setDiscountUntil(LocalDate discountUntil) { this.discountUntil = discountUntil; }

    @Transient
    public boolean isDiscountActive(LocalDate today) {
        return discountPercent != null
                && discountPercent >= 1 && discountPercent <= 100
                && discountUntil != null
                && !discountUntil.isBefore(today);
    }

    @Transient
    public BigDecimal getDiscountedPrice(LocalDate today) {
        if (!isDiscountActive(today)) return price;

        BigDecimal multiplier = BigDecimal.valueOf(100 - discountPercent)
                .divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);

        return price.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }
}