package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.WishlistItemDao;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.WishlistItem;
import com.web.chocolateshop.service.ProductService;
import com.web.chocolateshop.service.WishlistService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WishlistServiceImpl implements WishlistService {

    private final WishlistItemDao wishlistItemDao;
    private final ProductService productService;

    public WishlistServiceImpl(WishlistItemDao wishlistItemDao, ProductService productService) {
        this.wishlistItemDao = wishlistItemDao;
        this.productService = productService;
    }

    @Override
    public void add(User user, Long productId) {
        if (user == null) throw new RuntimeException("Not logged in");
        // pošto je user.getId() long, ne može biti null
        long userId = user.getId();

        if (wishlistItemDao.existsByUserIdAndProductId(userId, productId)) return;

        Product p = productService.getById(productId);
        wishlistItemDao.save(new WishlistItem(user, p));
    }

    @Override
    public void remove(User user, Long productId) {
        if (user == null) throw new RuntimeException("Not logged in");
        long userId = user.getId();

        wishlistItemDao.deleteByUserIdAndProductId(userId, productId);
    }

    @Override
    public boolean isInWishlist(User user, Long productId) {
        if (user == null) return false;
        long userId = user.getId();

        return wishlistItemDao.existsByUserIdAndProductId(userId, productId);
    }

    @Override
    public List<WishlistItem> getForUser(User user) {
        if (user == null) throw new RuntimeException("Not logged in");
        long userId = user.getId();

        return wishlistItemDao.findByUserId(userId);
    }
}
