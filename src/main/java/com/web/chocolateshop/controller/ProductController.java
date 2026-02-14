package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.Category;
import com.web.chocolateshop.model.Factory;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.CategoryService;
import com.web.chocolateshop.service.FactoryService;
import com.web.chocolateshop.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final FactoryService factoryService;

    public ProductController(ProductService productService,
                             CategoryService categoryService,
                             FactoryService factoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.factoryService = factoryService;
    }

    private void requireAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (!(o instanceof User u) || u.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private boolean isAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        return (o instanceof User u) && u.getRole() == Role.ADMIN;
    }

    @GetMapping
    public String list(Model model, HttpSession session) {
        requireAdmin(session);
        model.addAttribute("products", productService.findAll());
        return "productsList";
    }

    @GetMapping("/new")
    public String createForm(Model model, HttpSession session) {
        requireAdmin(session);

        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("factories", factoryService.findAll());
        return "productsForm";
    }

    @PostMapping
    public String create(@ModelAttribute Product product,
                         @RequestParam("categoryId") Long categoryId,
                         @RequestParam("factoryId") Long factoryId,
                         HttpSession session,
                         Model model) {

        requireAdmin(session);

        try {
            Category category = categoryService.getById(categoryId);
            Factory factory = factoryService.findOne(factoryId);

            product.setCategory(category);
            product.setFactory(factory);

            productService.create(product);
            return "redirect:/";

        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("factories", factoryService.findAll());
            return "productsForm";
        }
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, HttpSession session) {
        Product product = productService.getById(id);
        LocalDate today = LocalDate.now();

        Object u = session.getAttribute("loggedUser");
        model.addAttribute("loggedUser", u);
        model.addAttribute("isLoggedIn", u instanceof User);
        model.addAttribute("isAdmin", isAdmin(session));

        model.addAttribute("today", today);


        model.addAttribute("product", product);
        model.addAttribute("p", product);

        return "productDetails";
    }
}
