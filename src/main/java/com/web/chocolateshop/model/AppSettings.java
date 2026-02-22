package com.web.chocolateshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "app_settings")
public class AppSettings {

    @Id
    private Long id = 1L; // uvijek 1 red

    @Column(name = "personalization_base_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal personalizationBasePrice = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    public AppSettings() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getPersonalizationBasePrice() { return personalizationBasePrice; }

    public void setPersonalizationBasePrice(BigDecimal p) {
        if (p == null) p = BigDecimal.ZERO;
        this.personalizationBasePrice = p.setScale(2, RoundingMode.HALF_UP);
    }
}