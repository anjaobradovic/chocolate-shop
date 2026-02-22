package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.LoyaltyCardRequest;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.LoyaltyService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/loyalty")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    public LoyaltyController(LoyaltyService loyaltyService) {
        this.loyaltyService = loyaltyService;
    }

    // ===== CUSTOMER: request loyalty card =====
    @PostMapping("/request")
    public String requestCard(HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("loggedUser");

        LoyaltyCardRequest req = loyaltyService.requestCard(user);

        if (req == null) {
            ra.addFlashAttribute("error",
                    "Ne možeš poslati zahtjev (možda već imaš karticu ili je zahtjev već poslat).");
        } else {
            ra.addFlashAttribute("success", "Uspješno ste zatražili loyalty karticu ✅");
        }

        return "redirect:/cart";
    }

    // ===== ADMIN: list pending requests =====
    @GetMapping("/admin/requests")
    public String adminRequests(Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/";
        model.addAttribute("requests", loyaltyService.pendingRequests());
        return "admin/loyaltyRequests";
    }

    // ===== ADMIN: approve =====
    @PostMapping("/admin/requests/{id}/approve")
    public String approve(@PathVariable Long id,
                          HttpSession session,
                          RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/";

        User admin = (User) session.getAttribute("loggedUser");
        boolean ok = loyaltyService.approveRequest(id, admin);

        ra.addFlashAttribute(ok ? "success" : "error",
                ok ? "Zahtjev odobren ✅" : "Neuspješno odobravanje ❌");

        return "redirect:/loyalty/admin/requests";
    }

    // ===== ADMIN: reject =====
    @PostMapping("/admin/requests/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam(required = false) String note,
                         HttpSession session,
                         RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/";

        User admin = (User) session.getAttribute("loggedUser");
        boolean ok = loyaltyService.rejectRequest(id, admin, note);

        ra.addFlashAttribute(ok ? "success" : "error",
                ok ? "Zahtjev odbijen ✅" : "Neuspješno odbijanje ❌");

        return "redirect:/loyalty/admin/requests";
    }

    private boolean isAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (!(o instanceof User u)) return false;
        return u.getRole() == Role.ADMIN;
    }
}
