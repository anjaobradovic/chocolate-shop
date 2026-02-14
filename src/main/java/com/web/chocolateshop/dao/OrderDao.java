package com.web.chocolateshop.dao;

import com.web.chocolateshop.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderDao extends JpaRepository<Order, Long> {

    List<Order> findByCustomerId(Long customerId);

}
