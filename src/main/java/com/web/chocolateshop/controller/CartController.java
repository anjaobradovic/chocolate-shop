package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.LoyaltyService;
import com.web.chocolateshop.service.OrderService;
import com.web.chocolateshop.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ProductService productService;
    private final OrderService orderService;
    private final LoyaltyService loyaltyService;

    public CartController(ProductService productService,
                          OrderService orderService,
                          LoyaltyService loyaltyService) {
        this.productService = productService;
        this.orderService = orderService;
        this.loyaltyService = loyaltyService;
    }

    private Cart getOrCreateCart(HttpSession session) {
        Object c = session.getAttribute(SessionKeys.CART);
        if (c instanceof Cart cart) return cart;

        Cart cart = new Cart();
        session.setAttribute(SessionKeys.CART, cart);
        return cart;
    }

    private User getLoggedUser(HttpSession session) {
        Object u = session.getAttribute("loggedUser"); // uskladi sa AuthController (ti koristiš "loggedUser")
        return (u instanceof User user) ? user : null;
    }

    private boolean isAdmin(HttpSession session) {
        User u = getLoggedUser(session);
        return u != null && u.getRole() == Role.ADMIN;
    }

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Cart cart = getOrCreateCart(session);
        LocalDate today = LocalDate.now();

        model.addAttribute("cart", cart);
        model.addAttribute("today", today);
        model.addAttribute("grandTotal", cart.getGrandTotal(today));

        User logged = getLoggedUser(session);
        boolean isLoggedIn = logged != null;

        model.addAttribute("loggedUser", logged);
        model.addAttribute("isLoggedIn", isLoggedIn);
        model.addAttribute("isAdmin", isAdmin(session));

        // loyalty info za prikaz na cart.html
        boolean hasCard = false;
        int cardPoints = 0;
        boolean hasPendingRequest = false;

        if (isLoggedIn && !isAdmin(session)) {
            var card = loyaltyService.getCardForCustomer(logged.getId());  // dodaj ovu metodu u LoyaltyService
            hasCard = (card != null);
            cardPoints = hasCard ? card.getPoints() : 0;
            hasPendingRequest = loyaltyService.hasPendingRequest(logged.getId()); // dodaj ovu metodu u LoyaltyService
        }

        model.addAttribute("hasCard", hasCard);
        model.addAttribute("cardPoints", cardPoints);
        model.addAttribute("hasPendingRequest", hasPendingRequest);

        return "cart";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam(name = "points", required = false) Integer points,
                           HttpSession session,
                           RedirectAttributes ra) {

        User user = getLoggedUser(session);
        if (user == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/cart");
            return "redirect:/auth/login";
        }
        if (user.getRole() == Role.ADMIN) {
            ra.addFlashAttribute("error", "Admin ne može kupovati.");
            return "redirect:/cart";
        }

        Cart cart = getOrCreateCart(session);
        if (cart == null || cart.isEmpty()) {
            ra.addFlashAttribute("error", "Korpa je prazna.");
            return "redirect:/cart";
        }

        int usePoints = (points == null) ? 0 : points;
        if (usePoints < 0) usePoints = 0;
        if (usePoints > 10) usePoints = 10;

        try {
            Long orderId = orderService.checkoutFromCart(user, cart, usePoints);
            cart.clear();
            ra.addFlashAttribute("success", "Kupovina uspješna ✅");
            return "redirect:/orders/" + orderId;
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cart";
        }
    }
}
