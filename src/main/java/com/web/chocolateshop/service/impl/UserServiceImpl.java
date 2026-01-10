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

        // lozinke moraju da se poklope
        if (user.getConfirmPassword() == null || !user.getConfirmPassword().equals(user.getPassword())) {
            throw new IllegalArgumentException("Lozinke se ne poklapaju.");
        }

        // datum rodjenja (po želji, možeš i ovo izbaciti ako specifikacija ne traži)
        LocalDate today = LocalDate.now();
        LocalDate minDate = today.minusYears(100);

        if (user.getBornDate() == null) {
            throw new IllegalArgumentException("Datum rođenja je obavezan.");
        }
        if (user.getBornDate().isAfter(today)) {
            throw new IllegalArgumentException("Datum rođenja ne može biti u budućnosti.");
        }
        if (user.getBornDate().isBefore(minDate)) {
            throw new IllegalArgumentException("Datum rođenja ne može biti stariji od 100 godina.");
        }

        // provjera da li postoji username/email
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Korisničko ime već postoji.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email već postoji.");
        }

        // sistemska polja
        user.setRole(Role.CUSTOMER);
        user.setTimeOfRegistration(LocalDateTime.now());

        // samo očisti confirmPassword (ne ide u bazu)
        user.setConfirmPassword(null);

        // snimi u bazu (lozinka ostaje plain text)
        return userRepository.save(user);
    }
}
