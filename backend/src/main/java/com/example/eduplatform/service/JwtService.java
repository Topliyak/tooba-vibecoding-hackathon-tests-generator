package com.example.eduplatform.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
    // Оставляем тот же ключ, что и в JwtAuthenticationFilter, чтобы всё работало из коробки
    private static final String SECRET_KEY = "mySecretKey";
    private static final long EXPIRATION_MS = 24 * 60 * 60 * 1000L; // 24 часа

    public String generateToken(String username, Long userId, String role) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + EXPIRATION_MS);

        return Jwts.builder()
                .setSubject(username)
                .addClaims(Map.of(
                        "role", role,
                        "userId", userId
                ))
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }
}