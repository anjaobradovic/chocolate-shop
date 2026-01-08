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

    // LIST
    @GetMapping
    public String list(Model model) {
        model.addAttribute("factories", factoryService.findAll());
        return "factoriesList";
    }

    // CREATE FORM
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("factory", new Factory());
        model.addAttribute("locations", locationService.findAll());
        return "factoriesForm";
    }

    // CREATE
    @PostMapping
    public String create(@ModelAttribute("factory") Factory factory,
                         @RequestParam(name = "locationId", required = false) Long locationId) {

        if (locationId != null) {
            Location location = locationService.findOne(locationId);
            factory.setLocation(location);
        }

        factoryService.save(factory);
        return "redirect:/factory";
    }

    // EDIT FORM
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Factory factory = factoryService.findOne(id);
        if (factory == null) return "redirect:/factory";

        model.addAttribute("factory", factory);
        model.addAttribute("locations", locationService.findAll());
        return "factoriesForm";
    }

    // UPDATE
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("factory") Factory factory,
                         @RequestParam(name = "locationId", required = false) Long locationId) {

        Factory existing = factoryService.findOne(id);
        if (existing == null) return "redirect:/factory";

        factory.setId(id);

        if (locationId != null) {
            Location location = locationService.findOne(locationId);
            factory.setLocation(location);
        } else {
            // Ako ne pošalješ locationId (npr. ne odabereš ništa), zadrži staru lokaciju
            factory.setLocation(existing.getLocation());
        }

        factoryService.update(factory);
        return "redirect:/factory";
    }

    // DELETE
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        factoryService.delete(id);
        return "redirect:/factory";
    }
}
