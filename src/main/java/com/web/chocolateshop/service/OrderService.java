package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.model.Order;
import com.web.chocolateshop.model.User;

public interface OrderService {
    Order checkout(User customer, Cart cart, int pointsToUse);
}
