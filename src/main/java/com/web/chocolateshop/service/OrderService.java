package com.web.chocolateshop.service;

import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.model.Order;
import com.web.chocolateshop.model.User;

public interface OrderService {

    // vraća kreirani Order (korisno ako hoćeš dalje prikaz)
    Order checkout(User customer, Cart cart, int pointsToUse);

    // vraća ID porudžbine (baš ono što CartController koristi za redirect)
    Long checkoutFromCart(User customer, Cart cart, int pointsToUse);

    Order findOne(Long id);
}
