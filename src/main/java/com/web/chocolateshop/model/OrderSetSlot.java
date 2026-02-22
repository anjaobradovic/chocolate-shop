package com.web.chocolateshop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
        name = "order_set_slots",
        uniqueConstraints = @UniqueConstraint(name = "uk_order_set_position", columnNames = {"order_set_id", "position"})
)
public class OrderSetSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_set_id", nullable = false)
    private OrderSet orderSet;

    @Column(nullable = false)
    private int position;

    @Column(name = "product_name", nullable = false, length = 120)
    private String productName;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO;

    public OrderSetSlot() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public OrderSet getOrderSet() { return orderSet; }
    public void setOrderSet(OrderSet orderSet) { this.orderSet = orderSet; }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}