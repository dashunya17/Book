package com.example.service.controller;

import com.example.service.dto.LoginRequest;
import com.example.service.entity.User;
import com.example.service.repository.UserRepository;
import com.example.service.service.CustomUserDetailsService;
import com.example.service.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userRepository.findByUserName(request.getUsername()).orElse(null);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "Неверное имя пользователя или пароль");
            return ResponseEntity.status(401).body(response);
        }

        if (!user.isEnabled()) {
            Map<String, String> response = new HashMap<>();
            response.put("Ошибка", "Аккаунт не активирован");
            return ResponseEntity.status(401).body(response);
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
            String jwtToken = jwtService.generateToken(userDetails);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Успешный вход");
            response.put("username", user.getUserName());
            response.put("role", user.getRoles());
            response.put("token", jwtToken);
            response.put("tokenType", "Bearer");
            response.put("expiresIn", "24 часа");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("Ошибка", "Ошибка аутентификации: " + e.getMessage());
            return ResponseEntity.status(401).body(response);
        }
    }
}