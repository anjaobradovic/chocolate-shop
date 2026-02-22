package com.web.chocolateshop.service.impl;

import com.web.chocolateshop.dao.UserDao;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.UserService;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

        // sistem rows
        user.setRole(Role.CUSTOMER);
        user.setTimeOfRegistration(LocalDateTime.now());

        // default: user is not blocked
        user.setBlocked(false);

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

        // blokirani ne mogu da se uloguju
        return userRepository
                .findByUsernameAndPasswordAndBlockedFalse(username.trim(), password)
                .orElse(null);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username.trim());
    }


    // -------------------------
    // ADMIN funkcije (za tabelu)
    // -------------------------

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public void blockUser(Long userId) {
        User u = userRepository.findById(userId).orElseThrow();

        // ne blokiramo admina
        if (u.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin user can not be blocked.");
        }

        u.setBlocked(true);
        userRepository.save(u);
    }

    public void unblockUser(Long userId) {
        User u = userRepository.findById(userId).orElseThrow();
        u.setBlocked(false);
        userRepository.save(u);
    }

    @Override
    public List<User> searchUsers(String q, Role role, String sortBy, String dir) {

        Specification<User> spec = (root, query, cb) -> cb.conjunction();

        if (q != null && !q.trim().isEmpty()) {
            String pattern = "%" + q.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("username")), pattern));
        }

        if (role != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("role"), role));
        }

        String prop = "username";
        if ("role".equalsIgnoreCase(sortBy)) prop = "role";

        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;

        return userRepository.findAll(spec, Sort.by(direction, prop));
    }

    @Override
    public User updateProfile(long userId, String username, String email, String name, String subname, LocalDate bornDate) {

        User u = userRepository.findById(userId).orElseThrow();

        String newUsername = username == null ? "" : username.trim();
        String newEmail = email == null ? "" : email.trim();

        // date checks (isti kao register)
        LocalDate today = LocalDate.now();
        LocalDate minDate = today.minusYears(100);

        if (bornDate == null) throw new IllegalArgumentException("Born date is required.");
        if (bornDate.isAfter(today)) throw new IllegalArgumentException("Can not be in the future.");
        if (bornDate.isBefore(minDate)) throw new IllegalArgumentException("Can not be older than 100 years");

        // username unique (ako se mijenja)
        if (!newUsername.equalsIgnoreCase(u.getUsername()) && userRepository.existsByUsername(newUsername)) {
            throw new IllegalArgumentException("Username already exist.");
        }

        // email unique (ako se mijenja)
        if (!newEmail.equalsIgnoreCase(u.getEmail()) && userRepository.existsByEmail(newEmail)) {
            throw new IllegalArgumentException("Email already exist.");
        }

        u.setUsername(newUsername);
        u.setEmail(newEmail);
        u.setName(name);
        u.setSubname(subname);
        u.setBornDate(bornDate);

        return userRepository.save(u);
    }

}
