package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.Category;
import com.web.chocolateshop.model.Factory;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.service.CategoryService;
import com.web.chocolateshop.service.FactoryService; // pretpostavka: već imaš
import com.web.chocolateshop.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        return "productsList";
    }

    @GetMapping("/new")
    public String createForm(Model model, HttpSession session) {
        // samo ulogovani mogu da kreiraju:
        // if (session.getAttribute("loggedUser") == null) return "redirect:/auth/login";

        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("factories", factoryService.findAll());
        return "productsForm";
    }

    @PostMapping
    public String create(@ModelAttribute Product product,
                         @RequestParam("categoryId") Long categoryId,
                         @RequestParam("factoryId") Long factoryId,
                         Model model) {

        try {
            Category category = categoryService.getById(categoryId); // ili findOne ako ti je tako u CategoryService
            Factory factory = factoryService.findOne(factoryId);

            product.setCategory(category);
            product.setFactory(factory);

            productService.create(product);
            return "redirect:/products"; // ili "/" ako hoces na pocetnu

        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("factories", factoryService.findAll());
            return "productForm";
        }
    }

}



