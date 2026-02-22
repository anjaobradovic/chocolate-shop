package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.Packaging;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.PackagingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/packaging")
public class PackagingController {

    private final PackagingService packagingService;

    public PackagingController(PackagingService packagingService) {
        this.packagingService = packagingService;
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
        model.addAttribute("packagings", packagingService.findAll());
        putNavbar(model, session);
        return "packagingList";
    }

    @GetMapping("/new")
    public String createForm(Model model, HttpSession session) {
        requireAdmin(session);
        model.addAttribute("packaging", new Packaging());
        putNavbar(model, session);
        return "packagingForm";
    }

    @PostMapping
    public String create(@ModelAttribute Packaging packaging,
                         HttpSession session,
                         RedirectAttributes ra,
                         Model model) {
        requireAdmin(session);
        try {
            packagingService.create(packaging);
            ra.addFlashAttribute("success", "Pakovanje kreirano ✅");
            return "redirect:/packaging";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("packaging", packaging);
            putNavbar(model, session);
            return "packagingForm";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, HttpSession session) {
        requireAdmin(session);
        Packaging p = packagingService.findOne(id);
        if (p == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        model.addAttribute("packaging", p);
        putNavbar(model, session);
        return "packagingForm";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute Packaging packaging,
                         HttpSession session,
                         RedirectAttributes ra,
                         Model model) {
        requireAdmin(session);
        try {
            packagingService.update(id, packaging);
            ra.addFlashAttribute("success", "Pakovanje ažurirano ✅");
            return "redirect:/packaging";
        } catch (RuntimeException ex) {
            packaging.setId(id);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("packaging", packaging);
            putNavbar(model, session);
            return "packagingForm";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        requireAdmin(session);
        packagingService.delete(id);
        ra.addFlashAttribute("success", "Pakovanje obrisano ✅");
        return "redirect:/packaging";
    }
}