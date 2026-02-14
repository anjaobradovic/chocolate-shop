package com.web.chocolateshop.controller;

import com.web.chocolateshop.dto.ProductSearchCriteria;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.CategoryService;
import com.web.chocolateshop.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public HomeController(ProductService productService,
                          CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping({"/", "/home"})
    public String home(
            @ModelAttribute("criteria") ProductSearchCriteria criteria,
            HttpSession session,
            Model model
    ) {
        boolean isAdmin = isAdmin(session);
        LocalDate today = LocalDate.now();

        Object u = session.getAttribute("loggedUser");
        model.addAttribute("loggedUser", u);
        model.addAttribute("isLoggedIn", u instanceof User);
        model.addAttribute("isAdmin", isAdmin);

        boolean hasSearch =
                notBlank(criteria.getName()) ||
                        criteria.getCategoryId() != null ||
                        notBlank(criteria.getFactoryName()) ||
                        criteria.getMinPrice() != null ||
                        criteria.getMaxPrice() != null ||
                        criteria.getMinQty() != null ||
                        Boolean.TRUE.equals(criteria.getSimilar()) ||
                        (isAdmin && notBlank(criteria.getCode()));

        List<Product> products;

        if (!hasSearch) {
            products = productService.findActiveDiscountProducts(today);
            model.addAttribute("mode", "discount");

            // SORT za inicijalni prikaz (akcije)
            if (notBlank(criteria.getSortBy())) {
                products = productService.sortInMemory(products, criteria, isAdmin);
            }
        } else {
            products = productService.search(criteria, isAdmin);
            model.addAttribute("mode", "search");
        }

        model.addAttribute("products", products);
        model.addAttribute("today", today);
        model.addAttribute("categories", categoryService.findAll());

        return "home";
    }

    private boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private boolean isAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (o instanceof User u) {
            return u.getRole() == Role.ADMIN;
        }
        return false;
    }
}
