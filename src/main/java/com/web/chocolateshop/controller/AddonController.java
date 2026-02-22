package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.Addon;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.AddonService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/addons")
public class AddonController {

    private final AddonService addonService;

    public AddonController(AddonService addonService) {
        this.addonService = addonService;
    }

    private User getLoggedUser(HttpSession session) {
        Object u = session.getAttribute(SessionKeys.LOGGED_USER);
        return (u instanceof User user) ? user : null;
    }

    private void requireAdmin(HttpSession session) {
        User u = getLoggedUser(session);
        if (u == null || u.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private void putNavbar(Model model, HttpSession session) {
        User u = getLoggedUser(session);
        model.addAttribute("loggedUser", u);
        model.addAttribute("isLoggedIn", u != null);
        model.addAttribute("isAdmin", u != null && u.getRole() == Role.ADMIN);
    }

    @GetMapping
    public String list(Model model, HttpSession session) {
        requireAdmin(session);
        model.addAttribute("addons", addonService.findAll());
        putNavbar(model, session);
        return "addonsList";
    }

    @GetMapping("/new")
    public String createForm(Model model, HttpSession session) {
        requireAdmin(session);
        model.addAttribute("addon", new Addon());
        putNavbar(model, session);
        return "addonsForm";
    }

    @PostMapping
    public String create(@ModelAttribute Addon addon,
                         HttpSession session,
                         RedirectAttributes ra,
                         Model model) {
        requireAdmin(session);
        try {
            addonService.create(addon);
            ra.addFlashAttribute("success", "Dodatak kreiran ✅");
            return "redirect:/addons";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("addon", addon);
            putNavbar(model, session);
            return "addonsForm";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, HttpSession session) {
        requireAdmin(session);
        Addon addon = addonService.findOne(id);
        if (addon == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        model.addAttribute("addon", addon);
        putNavbar(model, session);
        return "addonsForm";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Addon addon,
                         HttpSession session,
                         RedirectAttributes ra,
                         Model model) {
        requireAdmin(session);
        try {
            addonService.update(id, addon);
            ra.addFlashAttribute("success", "Dodatak ažuriran ✅");
            return "redirect:/addons";
        } catch (RuntimeException ex) {
            addon.setId(id); // ✅ zato treba setId
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("addon", addon);
            putNavbar(model, session);
            return "addonsForm";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        requireAdmin(session);
        addonService.delete(id);
        ra.addFlashAttribute("success", "Dodatak obrisan ✅");
        return "redirect:/addons";
    }
}