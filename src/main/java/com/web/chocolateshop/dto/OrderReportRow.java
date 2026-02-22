package com.web.chocolateshop.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderReportRow {

    private final Long orderId;
    private final LocalDateTime createdAt;
    private final String customerUsername;

    // 1) Ukupan broj proizvoda (tumačim kao broj stavki u porudžbini)
    private final int totalProducts;

    // 2) Ukupna količina proizvoda (sum quantity)
    private final int totalQuantity;

    // 3) Ukupna cena porudžbine (order.total)
    private final BigDecimal orderTotal;

    // 4) Ukupan broj različitih proizvoda (distinct productId)
    private final int distinctProducts;

    public OrderReportRow(Long orderId,
                          LocalDateTime createdAt,
                          String customerUsername,
                          int totalProducts,
                          int totalQuantity,
                          BigDecimal orderTotal,
                          int distinctProducts) {
        this.orderId = orderId;
        this.createdAt = createdAt;
        this.customerUsername = customerUsername;
        this.totalProducts = totalProducts;
        this.totalQuantity = totalQuantity;
        this.orderTotal = orderTotal;
        this.distinctProducts = distinctProducts;
    }

    public Long getOrderId() { return orderId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getCustomerUsername() { return customerUsername; }

    public int getTotalProducts() { return totalProducts; }
    public int getTotalQuantity() { return totalQuantity; }
    public BigDecimal getOrderTotal() { return orderTotal; }
    public int getDistinctProducts() { return distinctProducts; }
}