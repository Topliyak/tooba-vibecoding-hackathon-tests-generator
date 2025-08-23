package com.example.eduplatform.controller;

import com.example.eduplatform.service.AuthService;
import com.example.eduplatform.service.RegistrationService;
import com.example.eduplatform.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.getOrDefault("username", credentials.get("login"));
        String password = credentials.get("password");
        try {
            Map<String, Object> result = authService.authenticate(username, password);

            Long userId = (Long) result.getOrDefault("userId", result.get("id"));
            String role = (String) result.get("role");
            String token = jwtService.generateToken(username, userId, role);

            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "role", role,
                    "userId", userId,
                    "username", username
            ));
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Пользователь не найден"));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Неверный логин или пароль"));
        } catch (InsufficientAuthenticationException e) {
            return ResponseEntity.status(403).body(Map.of("error", "Роль пользователя не найдена"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Внутренняя ошибка сервера"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", body.get("login"));
        String password = body.get("password");
        String role = body.get("role"); // "STUDENT" (по умолчанию) или "LECTOR"

        if (username == null || username.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "username is required"));
        }
        if (password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "password is required"));
        }

        try {
            Map<String, Object> result = registrationService.register(username, password, role);
            return ResponseEntity.status(201).body(result);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Внутренняя ошибка сервера"));
        }
    }
}