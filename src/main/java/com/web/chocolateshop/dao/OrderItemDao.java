package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemDao extends JpaRepository<OrderItem, Long> {

    boolean existsByProductId(Long productId);
}