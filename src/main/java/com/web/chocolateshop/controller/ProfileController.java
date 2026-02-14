package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.service.WishlistService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final WishlistService wishlistService;

    public ProfileController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {

        Object o = session.getAttribute(SessionKeys.LOGGED_USER);

        if (!(o instanceof User u)) {
            // ✅ redirect posle logina nazad na profile
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/profile");
            return "redirect:/auth/login";
        }

        model.addAttribute("loggedUser", u);
        model.addAttribute("wishlistItems", wishlistService.getForUser(u));

        return "profile";
    }
}
