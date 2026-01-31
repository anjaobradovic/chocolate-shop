package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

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
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.register(user);
            return "redirect:/auth/register?success";
        } catch (IllegalArgumentException ex) {
            // i18n: šaljemo ključ (ili možeš mapirati poruke na ključeve)
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("user", new User());
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(
            @ModelAttribute("user") User user,
            HttpSession session,
            Model model
    ) {
        String username = user.getUsername() == null ? null : user.getUsername().trim();
        String password = user.getPassword() == null ? null : user.getPassword().trim();

        User loggedUser = userService.login(username, password);

        if (loggedUser == null) {
            // provjera da li je korisnik blokiran (da prikažemo posebnu poruku)
            Optional<User> existing = userService.findByUsername(username);

            if (existing.isPresent() && existing.get().isBlocked()) {
                model.addAttribute("errorKey", "auth.login.blocked");
            } else {
                model.addAttribute("errorKey", "auth.login.error");
            }
            return "login";
        }

        // dodatna sigurnost: ako je admin, ok; ako je blocked, svakako ne bi prošao login,
        // ali neka ostane kao "double check"
        if (loggedUser.isBlocked()) {
            model.addAttribute("errorKey", "auth.login.blocked");
            return "login";
        }

        session.setAttribute("loggedUser", loggedUser);
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // (Opcionalno) helper ako negdje kasnije bude trebalo:
    private boolean isAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (!(o instanceof User u)) return false;
        return u.getRole() == Role.ADMIN;
    }
}
