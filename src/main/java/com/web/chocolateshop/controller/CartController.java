package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.model.CartItem;
import com.web.chocolateshop.model.Product;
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
        Object u = session.getAttribute(SessionKeys.LOGGED_USER);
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


        for (CartItem it : cart.getItems()) {
            Long pid = it.getProductId();
            if (pid == null) continue;

            Product fresh = productService.getByIdWithCategoryAndFactory(pid);
            if (fresh != null) it.setProduct(fresh);
        }

        User logged = getLoggedUser(session);
        boolean isLoggedIn = logged != null;

        model.addAttribute("cart", cart);
        model.addAttribute("today", today);
        model.addAttribute("grandTotal", cart.getGrandTotal(today));

        model.addAttribute("loggedUser", logged);
        model.addAttribute("isLoggedIn", isLoggedIn);
        model.addAttribute("isAdmin", isAdmin(session));

        boolean hasCard = false;
        int cardPoints = 0;
        boolean hasPendingRequest = false;

        if (isLoggedIn && !isAdmin(session)) {
            var card = loyaltyService.getCardForCustomer(logged.getId());
            hasCard = (card != null);
            cardPoints = hasCard ? card.getPoints() : 0;
            hasPendingRequest = loyaltyService.hasPendingRequest(logged.getId());
        }

        model.addAttribute("hasCard", hasCard);
        model.addAttribute("cardPoints", cardPoints);
        model.addAttribute("hasPendingRequest", hasPendingRequest);

        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") Long productId,
                            @RequestParam(name = "qty", defaultValue = "1") Integer qty,
                            @RequestParam(name = "returnTo", required = false) String returnTo,
                            HttpSession session,
                            RedirectAttributes ra) {

        if (qty == null || qty < 1) qty = 1;

        User logged = getLoggedUser(session);


        if (logged == null) {
            session.setAttribute(SessionKeys.PENDING_CART_PRODUCT_ID, productId);
            session.setAttribute(SessionKeys.PENDING_CART_QTY, qty);

            // 👇 OCJENA 10 — vrati na taj proizvod
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/products/" + productId);

            return "redirect:/auth/login";
        }

        Product p = productService.getByIdWithCategoryAndFactory(productId);
        if (p == null) {
            ra.addFlashAttribute("error", "Proizvod ne postoji.");
            return "redirect:/products/" + productId;
        }

        if (p.getQuantity() < qty) {
            ra.addFlashAttribute("error", "Nema dovoljno na stanju. Dostupno: " + p.getQuantity());
            return "redirect:/products/" + productId;
        }

        Cart cart = getOrCreateCart(session);
        cart.add(p, qty);

        ra.addFlashAttribute("success", "Dodato u korpu ✅");
        return "redirect:/products/" + productId;
    }

    @PostMapping("/update")
    public String updateQty(@RequestParam("productId") Long productId,
                            @RequestParam(name = "qty") Integer qty,
                            HttpSession session,
                            RedirectAttributes ra) {

        Cart cart = getOrCreateCart(session);
        if (qty == null) qty = 1;

        if (qty > 0) {
            Product p = productService.getByIdWithCategoryAndFactory(productId);
            if (p == null) {
                ra.addFlashAttribute("error", "Proizvod ne postoji.");
                return "redirect:/cart";
            }
            if (p.getQuantity() < qty) {
                ra.addFlashAttribute("error", "Nema dovoljno na stanju. Dostupno: " + p.getQuantity());
                return "redirect:/cart";
            }
        }

        cart.update(productId, qty);
        ra.addFlashAttribute("success", "Količina ažurirana ✅");
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam("productId") Long productId,
                         HttpSession session,
                         RedirectAttributes ra) {
        Cart cart = getOrCreateCart(session);
        cart.remove(productId);

        ra.addFlashAttribute("success", "Proizvod obrisan iz korpe ✅");
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clear(HttpSession session, RedirectAttributes ra) {
        Cart cart = getOrCreateCart(session);
        cart.clear();

        ra.addFlashAttribute("success", "Korpa ispražnjena ✅");
        return "redirect:/cart";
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
        if (cart.isEmpty()) {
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

    private String safeReturn(String returnTo, String fallback) {
        if (returnTo == null || returnTo.isBlank()) return fallback;
        if (returnTo.startsWith("http")) return fallback;
        if (!returnTo.startsWith("/")) return fallback;
        return returnTo;
    }
}