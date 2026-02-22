package com.web.chocolateshop.controller;

import com.web.chocolateshop.model.User;
import com.web.chocolateshop.model.enums.Role;
import com.web.chocolateshop.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    private User requireAdmin(HttpSession session) {
        Object o = session.getAttribute("loggedUser");
        if (!(o instanceof User u)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (u.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return u;
    }

    @GetMapping
    public String usersPage(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role,   // STRING
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "asc") String dir,
            HttpSession session,
            Model model
    ) {
        User admin = requireAdmin(session);

        // FIX: ako ti dođe "null" iz query stringa
        if ("null".equalsIgnoreCase(q)) q = null;
        if ("null".equalsIgnoreCase(role)) role = null;

        Role roleEnum = null;
        if (role != null && !role.isBlank()) {
            try {
                roleEnum = Role.valueOf(role);
            } catch (IllegalArgumentException ignored) {
                roleEnum = null;
            }
        }

        List<User> users = userService.searchUsers(q, roleEnum, sortBy, dir);

        // navbar state
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("loggedUser", admin);

        // page state
        model.addAttribute("users", users);
        model.addAttribute("q", q);
        model.addAttribute("role", roleEnum);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("dir", dir);
        model.addAttribute("roles", Role.values());

        return "admin/users";
    }

    @PostMapping("/{id}/block")
    public String block(
            @PathVariable Long id,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "asc") String dir,
            HttpSession session
    ) {
        requireAdmin(session);
        userService.blockUser(id);

        return "redirect:/admin/users?q=" + safe(q)
                + "&role=" + safe(role)
                + "&sortBy=" + safe(sortBy)
                + "&dir=" + safe(dir);
    }

    @PostMapping("/{id}/unblock")
    public String unblock(
            @PathVariable Long id,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "username") String sortBy,
            @RequestParam(defaultValue = "asc") String dir,
            HttpSession session
    ) {
        requireAdmin(session);
        userService.unblockUser(id);

        return "redirect:/admin/users?q=" + safe(q)
                + "&role=" + safe(role)
                + "&sortBy=" + safe(sortBy)
                + "&dir=" + safe(dir);
    }

    private String safe(Object o) {
        if (o == null) return "";
        String s = o.toString();
        return "null".equalsIgnoreCase(s) ? "" : s;
    }
}