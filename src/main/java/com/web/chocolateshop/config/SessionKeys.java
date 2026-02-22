package com.web.chocolateshop.config;

public final class SessionKeys {
    private SessionKeys() {}

    public static final String LOGGED_USER = "loggedUser";
    public static final String CART = "cart";

    // redirect nakon login-a
    public static final String AFTER_LOGIN_REDIRECT = "afterLoginRedirect";

    // pending add-to-cart (kad korisnik nije prijavljen)
    public static final String PENDING_CART_PRODUCT_ID = "pendingCartProductId";
    public static final String PENDING_CART_QTY = "pendingCartQty";
}