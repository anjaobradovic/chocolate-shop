package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.Category;
import com.web.chocolateshop.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        return "categoryForm";
    }

    @PostMapping
    public String create(@ModelAttribute Category category, Model model) {
        try {
            categoryService.create(category);
            model.addAttribute("category", new Category()); // očisti input
            model.addAttribute("success", "OK"); // poruka ide preko i18n ispod
            return "categoryForm";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            return "categoryForm";
        }
    }
}
