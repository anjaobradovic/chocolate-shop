package com.web.chocolateshop.service;

import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;

import java.util.List;
import java.util.Optional;

public interface UserService {

    // AUTH
    User register(User user);
    User login(String username, String password);
    Optional<User> findByUsername(String username);

    // ADMIN - listing/search/sort
    List<User> findAllUsers();
    List<User> searchUsers(String q, Role role, String sortBy, String dir);

    // ADMIN - block/unblock
    void blockUser(Long userId);
    void unblockUser(Long userId);

    User updateProfile(long userId, String username, String email, String name, String subname, java.time.LocalDate bornDate);
}
