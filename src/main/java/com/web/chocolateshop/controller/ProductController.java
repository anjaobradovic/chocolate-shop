package com.web.chocolateshop.controller;

import com.web.chocolateshop.config.SessionKeys;
import com.web.chocolateshop.model.Product;
import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.AddonService;
import com.web.chocolateshop.service.CategoryService;
import com.web.chocolateshop.service.FactoryService;
import com.web.chocolateshop.service.PackagingService;
import com.web.chocolateshop.service.ProductService;
import com.web.chocolateshop.service.SettingsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final FactoryService factoryService;

    private final AddonService addonService;
    private final PackagingService packagingService;
    private final SettingsService settingsService;

    public ProductController(ProductService productService,
                             CategoryService categoryService,
                             FactoryService factoryService,
                             AddonService addonService,
                             PackagingService packagingService,
                             SettingsService settingsService) {

        this.productService = productService;
        this.categoryService = categoryService;
        this.factoryService = factoryService;

        this.addonService = addonService;
        this.packagingService = packagingService;
        this.settingsService = settingsService;
    }

    // ===============================
    // SESSION HELPERS
    // ===============================
    private User getLoggedUser(HttpSession session) {
        Object o = session.getAttribute(SessionKeys.LOGGED_USER);
        return (o instanceof User u) ? u : null;
    }

    private boolean isAdmin(HttpSession session) {
        User u = getLoggedUser(session);
        return u != null && u.getRole() == Role.ADMIN;
    }

    private void requireAdmin(HttpSession session) {
        if (!isAdmin(session)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private void putNavbar(Model model, HttpSession session) {
        User u = getLoggedUser(session);
        model.addAttribute("loggedUser", u);
        model.addAttribute("isLoggedIn", u != null);
        model.addAttribute("isAdmin", u != null && u.getRole() == Role.ADMIN);
    }

    // ===============================
    // LIST (ADMIN)
    // ===============================
    @GetMapping
    public String list(Model model, HttpSession session) {
        requireAdmin(session);

        model.addAttribute("products", productService.findAll());
        putNavbar(model, session);

        return "productsList";
    }

    // ===============================
    // CREATE FORM (ADMIN)
    // ===============================
    @GetMapping("/new")
    public String createForm(Model model, HttpSession session) {
        requireAdmin(session);

        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("factories", factoryService.findAll());

        putNavbar(model, session);
        return "productsForm";
    }

    // ===============================
    // CREATE SUBMIT (ADMIN)
    // ===============================
    @PostMapping
    public String create(@ModelAttribute("product") Product product,
                         @RequestParam("categoryId") Long categoryId,
                         @RequestParam("factoryId") Long factoryId,
                         HttpSession session,
                         RedirectAttributes ra,
                         Model model) {

        requireAdmin(session);

        try {
            product.setCategory(categoryService.getById(categoryId));
            product.setFactory(factoryService.findOne(factoryId));

            productService.create(product);

            ra.addFlashAttribute("successKey", "products.msg.created");
            return "redirect:/products";

        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("factories", factoryService.findAll());

            putNavbar(model, session);
            return "productsForm";
        }
    }

    // ===============================
    // EDIT FORM (ADMIN)
    // ===============================
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, HttpSession session) {
        requireAdmin(session);

        Product product = productService.getByIdWithCategoryAndFactory(id);
        if (product == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("factories", factoryService.findAll());

        putNavbar(model, session);
        return "productsForm";
    }

    // ===============================
    // UPDATE (ADMIN)
    // ===============================
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("product") Product product,
                         @RequestParam("categoryId") Long categoryId,
                         @RequestParam("factoryId") Long factoryId,
                         HttpSession session,
                         RedirectAttributes ra,
                         Model model) {

        requireAdmin(session);

        try {
            product.setCategory(categoryService.getById(categoryId));
            product.setFactory(factoryService.findOne(factoryId));

            productService.update(id, product);

            ra.addFlashAttribute("successKey", "products.msg.updated");
            return "redirect:/products";

        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());

            // bitno: da form action radi i pri grešci
            product.setId(id);
            model.addAttribute("product", product);

            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("factories", factoryService.findAll());

            putNavbar(model, session);
            return "productsForm";
        }
    }

    // ===============================
    // DELETE (ADMIN)
    // ===============================
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        requireAdmin(session);

        try {
            productService.deleteIfNotPurchased(id);
            ra.addFlashAttribute("successKey", "products.msg.deleted");
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("errorKey", "products.msg.deleteDenied");
            ra.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/products";
    }

    // ===============================
    // DETAILS (PUBLIC)
    // ===============================
    @GetMapping("/{id}")
    public String details(@PathVariable Long id,
                          Model model,
                          HttpSession session,
                          @ModelAttribute("success") String success,
                          @ModelAttribute("error") String error) {

        Product product = productService.getByIdWithCategoryAndFactory(id);
        if (product == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        model.addAttribute("product", product);
        model.addAttribute("today", LocalDate.now());


        model.addAttribute("addons", addonService.findActive());
        model.addAttribute("packagingOptions", packagingService.findActive());
        model.addAttribute("personalizationBasePrice", settingsService.getPersonalizationBasePrice());

        if (success != null && !success.isBlank()) model.addAttribute("success", success);
        if (error != null && !error.isBlank()) model.addAttribute("error", error);

        putNavbar(model, session);
        return "productDetails";
    }
}