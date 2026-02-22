package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.SettingsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/settings")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    private User getLoggedUser(HttpSession session) {
        Object u = session.getAttribute(SessionKeys.LOGGED_USER);
        return (u instanceof User user) ? user : null;
    }

    private void requireAdmin(HttpSession session) {
        User u = getLoggedUser(session);
        if (u == null || u.getRole() != Role.ADMIN) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private void putNavbar(Model model, HttpSession session) {
        User u = getLoggedUser(session);
        model.addAttribute("loggedUser", u);
        model.addAttribute("isLoggedIn", u != null);
        model.addAttribute("isAdmin", u != null && u.getRole() == Role.ADMIN);
    }

    @GetMapping
    public String view(Model model, HttpSession session) {
        requireAdmin(session);
        model.addAttribute("basePrice", settingsService.getPersonalizationBasePrice());
        putNavbar(model, session);
        return "adminSettings";
    }

    @PostMapping
    public String update(@RequestParam("basePrice") BigDecimal basePrice,
                         HttpSession session,
                         RedirectAttributes ra) {
        requireAdmin(session);
        settingsService.setPersonalizationBasePrice(basePrice);
        ra.addFlashAttribute("success", "Podešavanja sačuvana ✅");
        return "redirect:/admin/settings";
    }
}