package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.Factory;
import com.web.chocolateshop.model.Location;
import com.web.chocolateshop.service.FactoryService;
import com.web.chocolateshop.service.LocationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/factories")
public class FactoryController {

    private final FactoryService factoryService;
    private final LocationService locationService;

    public FactoryController(FactoryService factoryService, LocationService locationService) {
        this.factoryService = factoryService;
        this.locationService = locationService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("factories", factoryService.findAll());
        return "factoriesList";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("factory", new Factory());
        model.addAttribute("locations", locationService.findAll());
        return "factoriesForm";
    }

    @PostMapping
    public String create(@ModelAttribute("factory") Factory factory,
                         @RequestParam(name = "locationId", required = false) Long locationId,
                         Model model) {

        if (locationId != null) {
            Location location = locationService.findOne(locationId);
            factory.setLocation(location);
        }

        Factory saved = factoryService.save(factory);
        if (saved == null) {
            model.addAttribute("error",
                    "Invalid input or TIN already exists. Name must be letters only, TIN must be a positive number, location is required, and image URL must start with http/https (if provided).");
            model.addAttribute("locations", locationService.findAll());
            model.addAttribute("factory", factory);
            return "factoriesForm";
        }

        return "redirect:/factories";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Factory factory = factoryService.findOne(id);
        if (factory == null) return "redirect:/factories";

        model.addAttribute("factory", factory);
        model.addAttribute("locations", locationService.findAll());
        return "factoriesForm";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("factory") Factory factory,
                         @RequestParam(name = "locationId", required = false) Long locationId,
                         Model model) {

        Factory existing = factoryService.findOne(id);
        if (existing == null) return "redirect:/factories";

        factory.setId(id);

        if (locationId != null) {
            Location location = locationService.findOne(locationId);
            factory.setLocation(location);
        } else {
            factory.setLocation(existing.getLocation());
        }

        // imageUrl dolazi iz forme automatski kroz @ModelAttribute ✅

        Factory updated = factoryService.update(factory);
        if (updated == null) {
            model.addAttribute("error",
                    "Invalid input or TIN already exists. Name must be letters only, TIN must be a positive number, location is required, and image URL must start with http/https (if provided).");
            model.addAttribute("locations", locationService.findAll());
            model.addAttribute("factory", factory);
            return "factoriesForm";
        }

        return "redirect:/factories";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Factory factory = factoryService.findOne(id);
        if (factory == null) return "redirect:/factories";

        model.addAttribute("factory", factory);
        return "factoryView";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        factoryService.delete(id);
        return "redirect:/factories";
    }
}
