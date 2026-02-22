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

        // ✅ FETCH: items + product + category + factory
        Order order;

        if (user.getRole() == Role.ADMIN) {
            order = orderService.findOneWithItems(id);
        } else {
            order = orderService.findOneForCustomerWithItems(id, user.getId());
        }

        if (order == null) return "redirect:/profile?orderNotFound";

        // navbar state
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("loggedUser", user);

        model.addAttribute("order", order);


        return "order-details";
    }
}