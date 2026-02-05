package com.example.service.controller;

import com.example.service.dto.OnRegistrationCompleteEvent;
import com.example.service.dto.RegistrationRequest;
import com.example.service.entity.User;
import com.example.service.repository.UserRepository;
import com.example.service.service.RecaptchaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RegistrationController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RecaptchaService recaptchaService;

    @Autowired
    ApplicationEventPublisher eventPublisher;

    public RegistrationController(UserRepository userRepository, PasswordEncoder passwordEncoder,  RecaptchaService recaptchaService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.recaptchaService = recaptchaService;
    }
    @PostMapping("/recaptcha/verify")
    public ResponseEntity<?> verifyRecaptcha(@RequestBody Map<String, String> request, HttpServletRequest httpRequest){
        Map<String, Object> response = new HashMap<>();
        String recaptchaToken = request.get("token");
        if(recaptchaToken == null || recaptchaToken.isEmpty()){
            response.put("success", false);
            response.put("message", "Токен не предоставлен");
            return ResponseEntity.badRequest().body(response);
        }
        String clientIp = getClientIp(httpRequest);
        boolean isValid = recaptchaService.verifyRecaptcha(recaptchaToken, clientIp);
        response.put("success", isValid);
        response.put("message", isValid ? "reCAPTCHA проверена успешно" : "reCAPTCHA проверка не пройдена");
        response.put("ip", clientIp);
        return ResponseEntity.ok(response);

    }
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegistrationRequest request, HttpServletRequest httpRequest){
        Map<String, String> response = new HashMap<>();

        if (!recaptchaService.verifyRecaptcha(request.getCaptchaToken(), getClientIp(httpRequest))) {
            response.put("Ошибка", "Проверка reCAPTCHA не пройдена");
            return ResponseEntity.badRequest().body(response);
        }

        if(!userRepository.findByUserName(request.getUsername()).isEmpty()){
            response.put("Ошибка", "Пользователь с таким именем существует");
            return ResponseEntity.badRequest().body(response);
        }
        if(!userRepository.findByEmail(request.getEmail()).isEmpty()){
            response.put("Ошибка", "Пользователь с такой почтой уже существует ");
            return ResponseEntity.badRequest().body(response);
        }
        try {
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            User newUser = new User(request.getUsername(), request.getEmail(), encodedPassword, "USER");
            userRepository.save(newUser);
            String appUrl = httpRequest.getContextPath();
            eventPublisher.publishEvent(new OnRegistrationCompleteEvent(newUser, httpRequest.getLocale(), appUrl));
            response.put("success", "true");
            response.put("message", "Пользователь успешно зарегистрирован");
            response.put("username", request.getUsername());
            return ResponseEntity.ok(response);
        }catch (RuntimeException ex){
            response.put("Ошибка", "Ошибка при отправке email: " + ex.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }

    }
    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null) {
            return xfHeader.split(",")[0];
        }
        return request.getRemoteAddr();
    }
}
