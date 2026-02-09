package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/actions")
public class AdminActionsController {

    private final ProductService productService;

    public AdminActionsController(ProductService productService) {
        this.productService = productService;
    }

    private void requireAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (!(o instanceof User u) || u.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping
    public String page(HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("products", productService.findAll());
        model.addAttribute("today", LocalDate.now());
        return "admin/actions";
    }

    @PostMapping
    public String setAction(
            @RequestParam Long productId,
            @RequestParam int percent,
            @RequestParam String until,
            HttpSession session
    ) {
        requireAdmin(session);
        LocalDate date = LocalDate.parse(until);
        productService.setDiscount(productId, percent, date);
        return "redirect:/admin/actions";
    }

    @PostMapping("/clear")
    public String clearAction(
            @RequestParam Long productId,
            HttpSession session
    ) {
        requireAdmin(session);
        productService.clearDiscount(productId);
        return "redirect:/admin/actions";
    }
}
