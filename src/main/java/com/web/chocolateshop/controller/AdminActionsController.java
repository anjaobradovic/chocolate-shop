package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Map;

@Controller
@RequestMapping("/admin/actions")
public class AdminActionsController {

    private final ProductService productService;

    public AdminActionsController(ProductService productService) {
        this.productService = productService;
    }

    private User requireAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (!(o instanceof User u) || u.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return u;
    }

    @GetMapping
    public String page(HttpSession session, Model model) {
        User admin = requireAdmin(session);

        LocalDate today = LocalDate.now();

        // navbar state
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("loggedUser", admin);

        // page state
        model.addAttribute("products", productService.findAll());
        model.addAttribute("today", today);

        return "admin/actions";
    }

    // =========================================================
    // AJAX: SET ACTION (fetch)
    // POST /admin/actions/set
    // Body: productId, percent, until
    // =========================================================
    @PostMapping(value = "/set", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> setActionAjax(
            @RequestParam Long productId,
            @RequestParam int percent,
            @RequestParam String until,
            HttpSession session
    ) {
        requireAdmin(session);

        if (percent < 1 || percent > 100) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", "badPercent"
            ));
        }

        LocalDate date;
        try {
            date = LocalDate.parse(until);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", "badDate"
            ));
        }

        if (date.isBefore(LocalDate.now())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", "badDate"
            ));
        }

        // koristi postojecu logiku u service-u (RuntimeException ako je problem)
        productService.setDiscount(productId, percent, date);

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "productId", productId,
                "discountPercent", percent,
                "discountUntil", date.toString()
        ));
    }

    // AJAX: CLEAR ACTION (fetch)
    // POST /admin/actions/clear
    // Body: productId
    @PostMapping(value = "/clear", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<?> clearActionAjax(
            @RequestParam Long productId,
            HttpSession session
    ) {
        requireAdmin(session);

        productService.clearDiscount(productId);

        return ResponseEntity.ok(Map.of(
                "ok", true,
                "productId", productId
        ));
    }
}