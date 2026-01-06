package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.Location;
import com.web.chocolateshop.service.LocationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    // LIST
    @GetMapping
    public String list(Model model) {
        model.addAttribute("locations", locationService.findAll());
        return "locationsList";
    }

    // CREATE FORM
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("location", new Location());
        return "locationsForm";
    }

    // CREATE
    @PostMapping
    public String create(@ModelAttribute("location") Location location) {
        locationService.save(location);
        return "redirect:/locations";
    }

    // EDIT FORM
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Location location = locationService.findOne(id);
        if (location == null) return "redirect:/locations";
        model.addAttribute("location", location);
        return "locations/form";
    }

    // UPDATE
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("location") Location location) {
        location.setId(id);
        locationService.save(location);
        return "redirect:/locations";
    }

    // DELETE
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        locationService.delete(id);
        return "redirect:/locations";
    }
}
