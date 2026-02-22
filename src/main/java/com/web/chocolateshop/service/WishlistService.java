package com.web.chocolateshop.service;

import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.WishlistItem;

import java.util.List;

public interface WishlistService {
    void add(User user, Long productId);
    void remove(User user, Long productId);
    boolean isInWishlist(User user, Long productId);
    List<WishlistItem> getForUser(User user);
}
