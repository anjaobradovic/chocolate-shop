package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.dto.UserProfileForm;
import com.web.chocolateshop.model.Order;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.service.OrderService;
import com.web.chocolateshop.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final OrderService orderService;

    public ProfileController(UserService userService, OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;
    }

    private User requireLoggedUser(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (!(o instanceof User u)) return null;
        return u;
    }

    @GetMapping
    public String profile(Model model, HttpSession session) {

        User logged = requireLoggedUser(session);
        if (logged == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/profile");
            return "redirect:/auth/login";
        }

        User dbUser = userService.findByUsername(logged.getUsername()).orElse(logged);

        UserProfileForm form = new UserProfileForm();
        form.setUsername(dbUser.getUsername());
        form.setEmail(dbUser.getEmail());
        form.setName(dbUser.getName());
        form.setSubname(dbUser.getSubname());
        form.setBornDate(dbUser.getBornDate());

        List<Order> orders = orderService.findForCustomer(dbUser.getId());

        model.addAttribute("profile", form);
        model.addAttribute("orders", orders);

        model.addAttribute("isLoggedIn", true);
        model.addAttribute("loggedUser", dbUser);

        return "profile";
    }

    @PostMapping
    public String updateProfile(
            @Valid @ModelAttribute("profile") UserProfileForm form,
            BindingResult bindingResult,
            Model model,
            HttpSession session
    ) {
        User logged = requireLoggedUser(session);
        if (logged == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/profile");
            return "redirect:/auth/login";
        }

        User dbUser = userService.findByUsername(logged.getUsername()).orElse(logged);

        if (bindingResult.hasErrors()) {
            model.addAttribute("orders", orderService.findForCustomer(dbUser.getId()));
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("loggedUser", dbUser);
            return "profile";
        }

        try {
            User updated = userService.updateProfile(
                    logged.getId(),
                    form.getUsername(),
                    form.getEmail(),
                    form.getName(),
                    form.getSubname(),
                    form.getBornDate()
            );

            session.setAttribute("loggedUser", updated);

            return "redirect:/profile?success";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("orders", orderService.findForCustomer(dbUser.getId()));
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("loggedUser", dbUser);
            return "profile";
        }
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(@PathVariable Long id, Model model, HttpSession session) {

        User logged = requireLoggedUser(session);
        if (logged == null) {
            session.setAttribute(SessionKeys.AFTER_LOGIN_REDIRECT, "/profile/orders/" + id);
            return "redirect:/auth/login";
        }


        Order order = orderService.findOneForCustomerWithItems(id, logged.getId());
        if (order == null) {
            return "redirect:/profile?forbidden";
        }

        model.addAttribute("order", order);
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("loggedUser", logged);

        return "order-details";
    }
}