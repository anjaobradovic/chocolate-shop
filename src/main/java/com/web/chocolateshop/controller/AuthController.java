package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.User;
import com.web.chocolateshop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new User());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            Model model
    ) {
        // Ako postoji Bean Validation greška -> ostani na formi i prikaži field errors
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.register(user);
            return "redirect:/auth/register?success";
        } catch (IllegalArgumentException ex) {
            // Biznis greške (username/email postoji, datum, lozinke...)
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }
}
