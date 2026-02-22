package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.Order;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    private User getLoggedUser(HttpSession session) {
        Object u = session.getAttribute("loggedUser");
        return (u instanceof User user) ? user : null;
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id,
                       Model model,
                       HttpSession session) {

        User user = getLoggedUser(session);
        if (user == null) return "redirect:/auth/login";

        Order order = orderService.findOne(id);
        if (order == null) return "redirect:/";

        // ADMIN vidi sve
        if (user.getRole() != Role.ADMIN) {

            if (order.getCustomer() == null)
                return "redirect:/";

            if (order.getCustomer().getId() != user.getId())
                return "redirect:/";
        }

        model.addAttribute("order", order);
        return "order-details";
    }
}
