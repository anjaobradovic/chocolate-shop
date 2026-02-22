package com.web.chocolateshop.controller;

import com.web.chocolateshop.dto.OrderReportRow;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.ReportService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    private User requireAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (!(o instanceof User u) || u.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return u;
    }

    @GetMapping
    public String page(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String dir,
            HttpSession session,
            Model model
    ) {
        User admin = requireAdmin(session);

        // navbar
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("loggedUser", admin);
        model.addAttribute("isAdmin", true);

        LocalDate today = LocalDate.now();
        model.addAttribute("today", today);

        LocalDate fromDate = null;
        LocalDate toDate = null;

        try {
            if (from != null && !from.isBlank()) fromDate = LocalDate.parse(from);
            if (to != null && !to.isBlank()) toDate = LocalDate.parse(to);
        } catch (Exception ignored) {
            // ako user pokvari datum, samo pokaži stranicu bez rezultata
        }

        List<OrderReportRow> rows = (fromDate != null && toDate != null)
                ? reportService.ordersReport(fromDate, toDate, sortBy, dir)
                : List.of();

        int grandTotalQty = rows.stream().mapToInt(OrderReportRow::getTotalQuantity).sum();
        BigDecimal grandTotalPrice = rows.stream()
                .map(OrderReportRow::getOrderTotal)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("rows", rows);
        model.addAttribute("from", fromDate);
        model.addAttribute("to", toDate);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("dir", dir);

        model.addAttribute("grandTotalQty", grandTotalQty);
        model.addAttribute("grandTotalPrice", grandTotalPrice);

        return "admin/reports";
    }
}