package com.web.chocolateshop.config;

public final class SessionKeys {
    private SessionKeys() {}

    public static final String LOGGED_USER = "loggedUser";
    public static final String CART = "cart";

    // ✅ Jedan univerzalan ključ za redirect posle logina
    public static final String AFTER_LOGIN_REDIRECT = "afterLoginRedirect";
}