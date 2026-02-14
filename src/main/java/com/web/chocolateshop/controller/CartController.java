package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.dao.LoyaltyCardDao;
import com.web.chocolateshop.dao.LoyaltyCardRequestDao;
import com.web.chocolateshop.model.*;
import com.web.chocolateshop.model.enums.LoyaltyRequestStatus;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.OrderService;
import com.web.chocolateshop.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ProductService productService;
    private final OrderService orderService;
    private final LoyaltyCardDao loyaltyCardDao;
    private final LoyaltyCardRequestDao loyaltyCardRequestDao;

    public CartController(ProductService productService,
                          OrderService orderService,
                          LoyaltyCardDao loyaltyCardDao,
                          LoyaltyCardRequestDao loyaltyCardRequestDao) {
        this.productService = productService;
        this.orderService = orderService;
        this.loyaltyCardDao = loyaltyCardDao;
        this.loyaltyCardRequestDao = loyaltyCardRequestDao;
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

        // refresh proizvoda (da cena/popust/qty budu sveži)
        for (CartItem it : cart.getItems()) {
            if (it.getProduct() != null && it.getProduct().getId() != null) {
                Product fresh = productService.getById(it.getProduct().getId());
                it.setProduct(fresh);
            }
        }

        model.addAttribute("cart", cart);
        model.addAttribute("today", today);
        model.addAttribute("grandTotal", cart.getGrandTotal(today));

        User logged = getLoggedUser(session);
        model.addAttribute("loggedUser", logged);
        model.addAttribute("isLoggedIn", logged != null);
        model.addAttribute("isAdmin", isAdmin(session));

        // ===== Loyalty stanje =====
        boolean hasCard = false;
        int cardPoints = 0;
        boolean hasPendingRequest = false;

        if (logged != null) {
            Optional<LoyaltyCard> cardOpt = loyaltyCardDao.findByCustomerId(logged.getId());
            if (cardOpt.isPresent() && cardOpt.get().isActive()) {
                hasCard = true;
                cardPoints = cardOpt.get().getPoints();
            } else {
                hasPendingRequest = loyaltyCardRequestDao.existsByCustomerIdAndStatus(
                        logged.getId(), LoyaltyRequestStatus.PENDING
                );
            }
        }

        model.addAttribute("hasCard", hasCard);
        model.addAttribute("cardPoints", cardPoints);
        model.addAttribute("hasPendingRequest", hasPendingRequest);

        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") Long productId,
                            @RequestParam(value = "qty", required = false) Integer qty,
                            @RequestParam(value = "returnTo", required = false) String returnTo,
                            HttpSession session,
                            RedirectAttributes ra) {

        User logged = getLoggedUser(session);
        if (logged == null) {
            String redirectAfterLogin =
                    (returnTo != null && !returnTo.isBlank())
                            ? returnTo
                            : ("/products/" + productId);

            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, redirectAfterLogin);
            return "redirect:/auth/login";
        }

        Cart cart = getOrCreateCart(session);
        int q = (qty == null || qty < 1) ? 1 : qty;

        Product product = productService.getById(productId);

        int already = cart.getQty(productId);
        int stock = product.getQuantity();

        if (already + q > stock) {
            ra.addFlashAttribute("error",
                    "Na stanju je " + stock + " kom, a u korpi već imaš " + already + ".");
            return "redirect:" + ((returnTo != null && !returnTo.isBlank()) ? returnTo : ("/products/" + productId));
        }

        cart.add(product, q);
        ra.addFlashAttribute("success", "Proizvod je dodat u korpu ✅");

        return "redirect:" + ((returnTo != null && !returnTo.isBlank()) ? returnTo : "/cart");
    }

    @PostMapping("/update")
    public String updateQty(@RequestParam("productId") Long productId,
                            @RequestParam("qty") Integer qty,
                            HttpSession session,
                            RedirectAttributes ra) {

        Cart cart = getOrCreateCart(session);

        int q = (qty == null) ? 1 : qty;
        if (q < 1) q = 1;

        Product product = productService.getById(productId);
        int stock = product.getQuantity();

        if (q > stock) {
            ra.addFlashAttribute("error", "Na stanju je samo " + stock + " kom.");
            return "redirect:/cart";
        }

        cart.update(productId, q);
        ra.addFlashAttribute("success", "Količina ažurirana ✏️");
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam("productId") Long productId,
                         HttpSession session,
                         RedirectAttributes ra) {

        Cart cart = getOrCreateCart(session);
        cart.remove(productId);

        ra.addFlashAttribute("success", "Proizvod uklonjen iz korpe 🗑️");
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clear(HttpSession session, RedirectAttributes ra) {
        Cart cart = getOrCreateCart(session);
        cart.clear();

        ra.addFlashAttribute("success", "Korpa je ispražnjena 🧹");
        return "redirect:/cart";
    }

    // ===== Checkout =====
    @PostMapping("/checkout")
    public String checkout(@RequestParam(name = "points", defaultValue = "0") Integer points,
                           HttpSession session,
                           RedirectAttributes ra) {

        User logged = getLoggedUser(session);
        if (logged == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/cart");
            return "redirect:/auth/login";
        }

        Cart cart = getOrCreateCart(session);
        if (cart.isEmpty()) {
            ra.addFlashAttribute("error", "Korpa je prazna.");
            return "redirect:/cart";
        }

        int pts = (points == null) ? 0 : points;
        if (pts < 0) pts = 0;
        if (pts > 10) pts = 10;

        Order created = orderService.checkout(logged, cart, pts);

        if (created == null) {
            ra.addFlashAttribute("error", "Kupovina nije uspela. Proveri korpu i pokušaj ponovo.");
            return "redirect:/cart";
        }

        cart.clear();
        session.setAttribute(SessionKeys.CART, cart);

        ra.addFlashAttribute("success", "Kupovina uspešna ✅");
        return "redirect:/orders/" + created.getId();
    }
}
