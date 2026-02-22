package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.model.Order;
import com.web.chocolateshop.model.User;

import java.util.List;

public interface OrderService {

    Order findOne(Long id);

    // NOVO: za view detalja (ADMIN ili customer)
    Order findOneWithItems(Long orderId);

    Order checkout(User customer, Cart cart, int pointsToUse);

    Long checkoutFromCart(User customer, Cart cart, int pointsToUse);

    List<Order> findForCustomer(Long customerId);

    Order findOneForCustomerWithItems(Long orderId, Long customerId);
}