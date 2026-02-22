package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.dao.SetTemplateDao;
import com.web.chocolateshop.model.SetTemplate;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/set-templates")
public class AdminSetTemplateController {

    private final SetTemplateDao setTemplateDao;

    public AdminSetTemplateController(SetTemplateDao setTemplateDao) {
        this.setTemplateDao = setTemplateDao;
    }

    private User getLoggedUser(HttpSession session) {
        Object o = session.getAttribute(SessionKeys.LOGGED_USER);
        return (o instanceof User u) ? u : null;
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
    public String list(Model model, HttpSession session) {
        requireAdmin(session);
        model.addAttribute("templates", setTemplateDao.findAll());
        putNavbar(model, session);
        return "admin-set-templates";
    }

    @GetMapping("/new")
    public String createForm(Model model, HttpSession session) {
        requireAdmin(session);
        model.addAttribute("template", new SetTemplate());
        putNavbar(model, session);
        return "admin-set-template-form";
    }

    @PostMapping
    public String create(@ModelAttribute("template") SetTemplate template,
                         HttpSession session,
                         RedirectAttributes ra,
                         Model model) {
        requireAdmin(session);

        try {
            validate(template, null);
            setTemplateDao.save(template);
            ra.addFlashAttribute("success", "Sačuvano ✅");
            return "redirect:/admin/set-templates";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            putNavbar(model, session);
            return "admin-set-template-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, HttpSession session) {
        requireAdmin(session);
        SetTemplate t = setTemplateDao.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("template", t);
        putNavbar(model, session);
        return "admin-set-template-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("template") SetTemplate template,
                         HttpSession session,
                         RedirectAttributes ra,
                         Model model) {
        requireAdmin(session);

        try {
            template.setId(id);
            validate(template, id);
            setTemplateDao.save(template);
            ra.addFlashAttribute("success", "Sačuvano ✅");
            return "redirect:/admin/set-templates";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            putNavbar(model, session);
            return "admin-set-template-form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        requireAdmin(session);
        setTemplateDao.deleteById(id);
        ra.addFlashAttribute("success", "Obrisano ✅");
        return "redirect:/admin/set-templates";
    }

    private void validate(SetTemplate t, Long id) {
        if (t.getName() == null || t.getName().trim().isEmpty()) throw new IllegalArgumentException("Naziv je obavezan.");
        t.setName(t.getName().trim());

        if (t.getRows() <= 0 || t.getCols() <= 0) throw new IllegalArgumentException("Dimenzije moraju biti > 0.");

        if (t.getBasePrice() == null) t.setBasePrice(BigDecimal.ZERO);
        if (t.getBasePrice().compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Početna cijena ne može biti negativna.");

        if (id == null) {
            if (setTemplateDao.existsByNameIgnoreCase(t.getName())) throw new IllegalArgumentException("Naziv već postoji.");
        } else {
            if (setTemplateDao.existsByNameIgnoreCaseAndIdNot(t.getName(), id)) throw new IllegalArgumentException("Naziv već postoji.");
        }
    }
}