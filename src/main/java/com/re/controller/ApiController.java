package com.re.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiController {

    @PostMapping("/auth/register")
    public String register() {
        return "Register endpoint (public)";
    }

    @PostMapping("/auth/login")
    public String login() {
        return "Login endpoint (public)";
    }

    @GetMapping("/customers")
    public String getCustomers() {
        return "List of customers (authenticated only)";
    }

    @GetMapping("/services")
    public String getServices() {
        return "List of services (authenticated only)";
    }
}
