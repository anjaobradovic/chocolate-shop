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

    @GetMapping
    public String list(Model model) {
        model.addAttribute("locations", locationService.findAll());
        return "locationsList";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("location", new Location());
        return "locationsForm";
    }

    @PostMapping
    public String create(@ModelAttribute("location") Location location, Model model) {
        Location saved = locationService.save(location);

        if (saved == null) {
            model.addAttribute("error",
                    "Invalid input or location already exists. Please use letters only and fill all fields.");
            // zadrži unijete vrijednosti u formi
            model.addAttribute("location", location);
            return "locationsForm";
        }

        return "redirect:/locations";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Location location = locationService.findOne(id);
        if (location == null) return "redirect:/locations";
        model.addAttribute("location", location);

        // kod tebe je bilo "locations/form" a fajl je "locationsForm"
        return "locationsForm";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("location") Location location,
                         Model model) {

        location.setId(id);
        Location updated = locationService.update(location);

        if (updated == null) {
            model.addAttribute("error",
                    "Invalid input or location already exists. Please use letters only and fill all fields.");
            model.addAttribute("location", location);
            return "locationsForm";
        }

        return "redirect:/locations";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Location location = locationService.findOne(id);
        if (location == null) return "redirect:/locations";

        model.addAttribute("location", location);
        return "locationView";
    }



    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        locationService.delete(id);
        return "redirect:/locations";
    }
}
