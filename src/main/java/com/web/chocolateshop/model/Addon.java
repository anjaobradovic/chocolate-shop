package com.web.chocolateshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "addons")
public class Addon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true, length=120)
    private String name;

    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal price = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(nullable=false)
    private boolean active = true;

    public Addon() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; } // ✅ BITNO (za edit form)

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) {
        if (price == null) price = BigDecimal.ZERO;
        this.price = price.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}