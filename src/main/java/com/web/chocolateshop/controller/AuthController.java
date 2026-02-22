package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.ProductService;
import com.web.chocolateshop.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final ProductService productService;

    public AuthController(UserService userService,
                          ProductService productService) {
        this.userService = userService;
        this.productService = productService;
    }

    // ================= REGISTER =================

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
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.register(user);
            redirectAttributes.addFlashAttribute("successKey", "auth.register.success");
            return "redirect:/auth/login";

        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    // ================= LOGIN =================

    @GetMapping("/login")
    public String loginForm(Model model) {
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new User());
        }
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
            Optional<User> existing = userService.findByUsername(username);

            if (existing.isPresent() && existing.get().isBlocked()) {
                model.addAttribute("errorKey", "auth.login.blocked");
            } else {
                model.addAttribute("errorKey", "auth.login.error");
            }
            return "login";
        }

        if (loggedUser.isBlocked()) {
            model.addAttribute("errorKey", "auth.login.blocked");
            return "login";
        }


        session.setAttribute(SessionKeys.LOGGED_USER, loggedUser);

        // PENDING ADD TO CART LOGIC

        Object pendingPid = session.getAttribute(SessionKeys.PENDING_CART_PRODUCT_ID);
        Object pendingQty = session.getAttribute(SessionKeys.PENDING_CART_QTY);

        if (pendingPid instanceof Long pid) {

            int q = 1;
            if (pendingQty instanceof Integer qi && qi > 0) q = qi;

            Product p = productService.getByIdWithCategoryAndFactory(pid);

            if (p != null && p.getQuantity() > 0) {

                if (q > p.getQuantity()) {
                    q = p.getQuantity();
                }

                Cart cart;
                Object c = session.getAttribute(SessionKeys.CART);

                if (c instanceof Cart existingCart) {
                    cart = existingCart;
                } else {
                    cart = new Cart();
                    session.setAttribute(SessionKeys.CART, cart);
                }

                if (q >= 1) {
                    cart.addSimple(p, q);
                }
            }

            session.removeAttribute(SessionKeys.PENDING_CART_PRODUCT_ID);
            session.removeAttribute(SessionKeys.PENDING_CART_QTY);
        }

        // REDIRECT LOGIC

        Object after = session.getAttribute(SessionKeys.AFTER_LOGIN_REDIRECT);

        if (after instanceof String s && !s.isBlank()) {
            session.removeAttribute(SessionKeys.AFTER_LOGIN_REDIRECT);
            return "redirect:" + s;
        }

        return "redirect:/";
    }

    // ================= LOGOUT =================

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private boolean isAdmin(HttpSession session) {
        Object o = session.getAttribute(SessionKeys.LOGGED_USER);
        if (!(o instanceof User u)) return false;
        return u.getRole() == Role.ADMIN;
    }
}