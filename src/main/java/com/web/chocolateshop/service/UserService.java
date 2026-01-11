package com.web.chocolateshop.service;

import com.web.chocolateshop.model.User;

public interface UserService {
    User register(User user);
    User login(String username, String password);
}
