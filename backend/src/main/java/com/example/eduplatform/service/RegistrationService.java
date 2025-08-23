package com.example.eduplatform.service;

import com.example.eduplatform.model.LectorAccount;
import com.example.eduplatform.model.StudentAccount;
import com.example.eduplatform.model.Users;
import com.example.eduplatform.repository.LectorAccountRepository;
import com.example.eduplatform.repository.StudentAccountRepository;
import com.example.eduplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RegistrationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LectorAccountRepository lectorAccountRepository;

    @Autowired
    private StudentAccountRepository studentAccountRepository;

    // Максимально простая регистрация:
    // - сохраняем пароль как есть в поле passwordHash
    // - роль по умолчанию STUDENT (можно передать role=LECTOR)
    public Map<String, Object> register(String username, String password, String role) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (password == null) {
            throw new IllegalArgumentException("Password is required");
        }

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalStateException("Username already exists");
        }

        Users user = new Users();
        user.setUsername(username);
        user.setPasswordHash(password); // пишем пароль в открытую

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // На случай гонки/уникального индекса
            throw new IllegalStateException("Username already exists");
        }

        String normalizedRole = (role == null || role.isBlank()) ? "STUDENT" : role.trim().toUpperCase();

        switch (normalizedRole) {
            case "LECTOR" -> {
                LectorAccount la = new LectorAccount();
                la.setUsers(user);
                lectorAccountRepository.save(la);
            }
            case "STUDENT" -> {
                StudentAccount sa = new StudentAccount();
                sa.setUsers(user);
                studentAccountRepository.save(sa);
            }
            default -> {
                // Неподдерживаемую роль просто игнорируем (или можно кинуть ошибку)
                normalizedRole = "UNKNOWN";
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("role", normalizedRole);
        return result;
    }
}