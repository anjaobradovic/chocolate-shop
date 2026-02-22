package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.Cart;
import com.web.chocolateshop.model.ProductSet;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.ProductService;
import com.web.chocolateshop.service.SetService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sets")
public class SetController {

    private final SetService setService;
    private final ProductService productService;

    public SetController(SetService setService, ProductService productService) {
        this.setService = setService;
        this.productService = productService;
    }

    private User getLoggedUser(HttpSession session) {
        Object o = session.getAttribute(SessionKeys.LOGGED_USER);
        return (o instanceof User u) ? u : null;
    }

    private Cart getOrCreateCart(HttpSession session) {
        Object c = session.getAttribute(SessionKeys.CART);
        if (c instanceof Cart cart) return cart;
        Cart cart = new Cart();
        session.setAttribute(SessionKeys.CART, cart);
        return cart;
    }

    private void putNavbar(Model model, HttpSession session) {
        User u = getLoggedUser(session);
        model.addAttribute("loggedUser", u);
        model.addAttribute("isLoggedIn", u != null);
        model.addAttribute("isAdmin", u != null && u.getRole() == Role.ADMIN);
    }

    @GetMapping("/templates")
    public String templates(Model model, HttpSession session) {
        User u = getLoggedUser(session);
        if (u == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/sets/templates");
            return "redirect:/auth/login";
        }
        if (u.getRole() == Role.ADMIN) return "redirect:/";

        model.addAttribute("templates", setService.listActiveTemplates());
        putNavbar(model, session);
        return "sets-templates";
    }

    @PostMapping("/create")
    public String create(@RequestParam("templateId") Long templateId,
                         HttpSession session,
                         RedirectAttributes ra) {
        User u = getLoggedUser(session);
        if (u == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/sets/templates");
            return "redirect:/auth/login";
        }
        if (u.getRole() == Role.ADMIN) return "redirect:/";

        try {
            ProductSet ps = setService.createDraft(templateId, u.getId());
            return "redirect:/sets/" + ps.getId() + "/edit";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/sets/templates";
        }
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") Long id, Model model, HttpSession session) {
        User u = getLoggedUser(session);
        if (u == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/sets/" + id + "/edit");
            return "redirect:/auth/login";
        }
        if (u.getRole() == Role.ADMIN) return "redirect:/";

        ProductSet ps = setService.getDraftForEdit(id, u.getId());
        if (ps == null) return "redirect:/sets/templates";

        model.addAttribute("set", ps);
        model.addAttribute("products", productService.findAll());
        putNavbar(model, session);
        return "sets-edit";
    }

    @PostMapping("/{id}/slot")
    public String setSlot(@PathVariable("id") Long id,
                          @RequestParam("position") int position,
                          @RequestParam(name = "productId", required = false) Long productId,
                          HttpSession session,
                          RedirectAttributes ra) {
        User u = getLoggedUser(session);
        if (u == null) return "redirect:/auth/login";
        if (u.getRole() == Role.ADMIN) return "redirect:/";

        try {
            setService.setSlotProduct(id, u.getId(), position, productId);
            return "redirect:/sets/" + id + "/edit";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/sets/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/add-to-cart")
    public String addToCart(@PathVariable("id") Long id,
                            HttpSession session,
                            RedirectAttributes ra) {
        User u = getLoggedUser(session);
        if (u == null) return "redirect:/auth/login";
        if (u.getRole() == Role.ADMIN) return "redirect:/";

        try {
            ProductSet ps = setService.markReady(id, u.getId());
            Cart cart = getOrCreateCart(session);
            cart.addSet(
                    ps.getId(),
                    ps.getTemplate().getName(),
                    ps.getTemplate().getRows(),
                    ps.getTemplate().getCols(),
                    ps.getTotalPrice()
            );
            ra.addFlashAttribute("success", "Set dodat u korpu ✅");
            return "redirect:/cart";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/sets/" + id + "/edit";
        }
    }
}