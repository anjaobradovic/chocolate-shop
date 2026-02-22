package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.*;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ProductService productService;
    private final OrderService orderService;
    private final LoyaltyService loyaltyService;

    private final AddonService addonService;
    private final PackagingService packagingService;
    private final SettingsService settingsService;

    public CartController(ProductService productService,
                          OrderService orderService,
                          LoyaltyService loyaltyService,
                          AddonService addonService,
                          PackagingService packagingService,
                          SettingsService settingsService) {

        this.productService = productService;
        this.orderService = orderService;
        this.loyaltyService = loyaltyService;

        this.addonService = addonService;
        this.packagingService = packagingService;
        this.settingsService = settingsService;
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

        // rehydrate products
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

    // ================= NORMAL ADD =================

    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") Long productId,
                            @RequestParam(name = "qty", defaultValue = "1") Integer qty,
                            HttpSession session,
                            RedirectAttributes ra) {

        if (qty == null || qty < 1) qty = 1;

        User logged = getLoggedUser(session);

        if (logged == null) {
            session.setAttribute(SessionKeys.PENDING_CART_PRODUCT_ID, productId);
            session.setAttribute(SessionKeys.PENDING_CART_QTY, qty);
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
        cart.addSimple(p, qty);

        ra.addFlashAttribute("success", "Dodato u korpu ✅");
        return "redirect:/products/" + productId;
    }

    // ================= PERSONALIZED ADD =================

    @PostMapping("/add-personalized")
    public String addPersonalizedToCart(@RequestParam("productId") Long productId,
                                        @RequestParam(name = "qty", defaultValue = "1") Integer qty,
                                        @RequestParam(name = "addonIds", required = false) List<Long> addonIds,
                                        @RequestParam(name = "packagingId", required = false) Long packagingId,
                                        @RequestParam(name = "message", required = false) String message,
                                        HttpSession session,
                                        RedirectAttributes ra) {

        if (qty == null || qty < 1) qty = 1;

        User logged = getLoggedUser(session);
        if (logged == null) {
            // redirect to login (ocjena 10 behaviour)
            session.setAttribute(SessionKeys.PENDING_CART_PRODUCT_ID, productId);
            session.setAttribute(SessionKeys.PENDING_CART_QTY, qty);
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

        BigDecimal baseFee = settingsService.getPersonalizationBasePrice();

        // addons: sum + names
        BigDecimal addonsTotal = BigDecimal.ZERO;
        String addonsText = null;

        if (addonIds != null && !addonIds.isEmpty()) {
            Map<Long, Addon> map = new HashMap<>();
            for (Addon a : addonService.findActive()) map.put(a.getId(), a);

            List<String> names = new ArrayList<>();
            for (Long id : addonIds) {
                Addon a = map.get(id);
                if (a != null) {
                    names.add(a.getName());
                    if (a.getPrice() != null) addonsTotal = addonsTotal.add(a.getPrice());
                }
            }
            if (!names.isEmpty()) addonsText = String.join(", ", names);
        }

        // packaging
        String packagingText = null;
        if (packagingId != null) {
            Packaging pack = packagingService.findOne(packagingId);
            if (pack != null && pack.isActive()) packagingText = pack.getName();
        }

        // message normalize
        if (message != null) {
            message = message.trim();
            if (message.isEmpty()) message = null;
            if (message != null && message.length() > 200) message = message.substring(0, 200);
        }

        Cart cart = getOrCreateCart(session);
        cart.addPersonalized(p, qty, addonsText, packagingText, message, baseFee, addonsTotal);

        ra.addFlashAttribute("success", "Personalizovani proizvod dodat u korpu ✅");
        return "redirect:/products/" + productId;
    }

    // ================= UPDATE/REMOVE now by lineId =================

    @PostMapping("/update")
    public String updateQty(@RequestParam("lineId") String lineId,
                            @RequestParam(name = "qty") Integer qty,
                            HttpSession session,
                            RedirectAttributes ra) {

        Cart cart = getOrCreateCart(session);
        if (qty == null) qty = 1;

        // provjera zaliha: nađi stavku u korpi
        CartItem it = cart.getItems().stream()
                .filter(x -> lineId != null && lineId.equals(x.getLineId()))
                .findFirst()
                .orElse(null);

        if (it == null || it.getProductId() == null) {
            ra.addFlashAttribute("error", "Stavka ne postoji.");
            return "redirect:/cart";
        }

        if (qty > 0) {
            Product p = productService.getByIdWithCategoryAndFactory(it.getProductId());
            if (p == null) {
                ra.addFlashAttribute("error", "Proizvod ne postoji.");
                return "redirect:/cart";
            }
            if (p.getQuantity() < qty) {
                ra.addFlashAttribute("error", "Nema dovoljno na stanju. Dostupno: " + p.getQuantity());
                return "redirect:/cart";
            }
        }

        cart.update(lineId, qty);
        ra.addFlashAttribute("success", "Količina ažurirana ✅");
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam("lineId") String lineId,
                         HttpSession session,
                         RedirectAttributes ra) {
        Cart cart = getOrCreateCart(session);
        cart.remove(lineId);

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
}