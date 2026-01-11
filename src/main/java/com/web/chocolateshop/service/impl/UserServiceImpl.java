package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.UserDao;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userRepository;

    public UserServiceImpl(UserDao userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User register(User user) {

        // Matching passwords check
        if (user.getConfirmPassword() == null || !user.getConfirmPassword().equals(user.getPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }


        LocalDate today = LocalDate.now();
        LocalDate minDate = today.minusYears(100);

        if (user.getBornDate() == null) {
            throw new IllegalArgumentException("Born date is required.");
        }
        if (user.getBornDate().isAfter(today)) {
            throw new IllegalArgumentException("Can not be in the future.");
        }
        if (user.getBornDate().isBefore(minDate)) {
            throw new IllegalArgumentException("Can not be older than 100 years");
        }

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exist.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exist.");
        }

        // sistems rows
        user.setRole(Role.CUSTOMER);
        user.setTimeOfRegistration(LocalDateTime.now());

        // confirmPassword does not go in database
        user.setConfirmPassword(null);


        return userRepository.save(user);
    }

    @Override
    public User login(String username, String password) {

        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        if (password == null || password.trim().isEmpty()) {
            return null;
        }

        return userRepository
                .findByUsernameAndPassword(username.trim(), password)
                .orElse(null);
    }


}
