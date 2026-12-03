package com.ola.user_registration.controller;

import com.ola.user_registration.domain.User;
import com.ola.user_registration.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Single controller serving both the JSON REST API (/api/users/**)
 * and the HTML view (/view/users). Kept as one class to minimise class count.
 */
@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    // ---------- REST (JSON) ----------

    @PostMapping("/api/users") @ResponseBody
    public User register(@RequestBody Map<String, String> body) {
        return service.register(body.get("name"));
    }

    @GetMapping("/api/users") @ResponseBody
    public List<User> list(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant registeredAfter) {
        return registeredAfter == null ? service.all() : service.after(registeredAfter);
    }

    @GetMapping("/api/users/{id}/certificate") @ResponseBody
    public UserService.Metadata certificate(@PathVariable Long id) {
        return service.metadataOf(id);
    }

    // ---------- View (HTML) ----------

    @GetMapping("/view/users")
    public String view(Model model) {
        model.addAttribute("users", service.all());
        return "users";
    }

    @PostMapping("/view/users")
    public String viewRegister(@RequestParam String name, Model model) {
        try {
            service.register(name);
        } catch (ResponseStatusException e) {
            model.addAttribute("error", e.getReason());
        }
        return view(model);
    }
}
