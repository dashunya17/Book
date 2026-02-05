package com.example.service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController
{
    @GetMapping("/public")
    public String publicEndpoint() {
        return "Это публичный endpoint - доступен всем";
    }

    @GetMapping("/protected")
    public String protectedEndpoint() {
        return "Это защищенный endpoint - требуется JWT токен";
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminEndpoint() {
        return "Это endpoint только для ADMIN";
    }

    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public String userEndpoint() {
        return "Это endpoint только для USER";
    }
}
