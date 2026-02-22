package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.model.Order;
import com.web.chocolateshop.model.User;

import java.util.List;

public interface OrderService {


    List<Order> findForCustomer(Long customerId);


    Order findOneForCustomerWithItems(Long orderId, Long customerId);

    // checkout
    Order checkout(User customer, Cart cart, int pointsToUse);

    Long checkoutFromCart(User customer, Cart cart, int pointsToUse);

    Order findOne(Long id);
}