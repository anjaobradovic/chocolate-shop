package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.service.WishlistService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    private User getLoggedUser(HttpSession session) {
        Object u = session.getAttribute("loggedUser");
        return (u instanceof User user) ? user : null;
    }

    @GetMapping
    public String view(HttpSession session, Model model) {

        User user = getLoggedUser(session);
        if (user == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/wishlist");
            return "redirect:/auth/login";
        }

        model.addAttribute("loggedUser", user);
        model.addAttribute("items", wishlistService.getForUser(user));

        return "wishlist";
    }

    @PostMapping("/add")
    public String add(@RequestParam("productId") Long productId,
                      @RequestParam(value = "returnTo", required = false) String returnTo,
                      HttpSession session,
                      RedirectAttributes ra) {

        User user = getLoggedUser(session);
        if (user == null) {
            String redirect = (returnTo != null && !returnTo.isBlank()) ? returnTo : "/wishlist";
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, redirect);
            return "redirect:/auth/login";
        }

        String back = (returnTo != null && !returnTo.isBlank()) ? returnTo : "/wishlist";

        if (productId == null) {
            ra.addFlashAttribute("errorKey", "wishlist.error.invalidProduct");
            return "redirect:" + back;
        }

        boolean already = wishlistService.isInWishlist(user, productId);
        if (already) {
            ra.addFlashAttribute("errorKey", "wishlist.error.already");
        } else {
            wishlistService.add(user, productId);
            ra.addFlashAttribute("successKey", "wishlist.success.added");
        }

        return "redirect:" + back;
    }

    @PostMapping("/remove")
    public String remove(@RequestParam("productId") Long productId,
                         @RequestParam(value = "returnTo", required = false) String returnTo,
                         HttpSession session,
                         RedirectAttributes ra) {

        User user = getLoggedUser(session);
        if (user == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/profile");
            return "redirect:/auth/login";
        }

        String back = (returnTo != null && !returnTo.isBlank()) ? returnTo : "/profile";

        if (productId != null) {
            wishlistService.remove(user, productId);
            ra.addFlashAttribute("successKey", "wishlist.success.removed");
        }

        return "redirect:" + back;
    }
}