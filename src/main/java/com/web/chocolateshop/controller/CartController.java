package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.CartItem;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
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

    public CartController(ProductService productService) {
        this.productService = productService;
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

        // reload products (ako ti treba)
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
        Integer pq = product.getQuantity();
        int stock = (pq == null) ? 0 : pq;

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
        Integer pq = product.getQuantity();
        int stock = (pq == null) ? 0 : pq;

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
    public String clear(HttpSession session,
                        RedirectAttributes ra) {

        Cart cart = getOrCreateCart(session);
        cart.clear();

        ra.addFlashAttribute("success", "Korpa je ispražnjena 🧹");
        return "redirect:/cart";
    }
}
