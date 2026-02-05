package com.example.service.controller;

import com.example.service.entity.User;
import com.example.service.entity.VerificationToken;
import com.example.service.repository.UserRepository;
import com.example.service.service.VerificationTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/confirm")
public class ConfirmationController {

    @Autowired
    private VerificationTokenService tokenService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> confirmRegistration(@RequestParam("token") String token){
        Map<String,String> response = new HashMap<>();
        VerificationToken verificationToken = tokenService.getVerificationToken(token);
        if(verificationToken == null){
            response.put("Ошибка", "Неверный токен");
            return ResponseEntity.badRequest().body(response);
        }
        User user = verificationToken.getUser();
        if(tokenService.isTokenExpired(verificationToken)){
            response.put("Ошибка", "Токен истек");
            return ResponseEntity.badRequest().body(response);
        }
        user.setEnabled(true);
        userRepository.save(user);
        tokenService.deleteToken(verificationToken);
        response.put("success", "true");
        response.put("message", "Аккаунт успешно активирован");
        return ResponseEntity.ok(response);
    }
}
