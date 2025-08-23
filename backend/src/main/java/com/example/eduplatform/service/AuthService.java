package com.example.eduplatform.service;

import com.example.eduplatform.model.User;
import com.example.eduplatform.repository.UserRepository;
import com.example.eduplatform.repository.LectorAccountRepository;
import com.example.eduplatform.repository.StudentAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LectorAccountRepository lectorAccountRepository;

    @Autowired
    private StudentAccountRepository studentAccountRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Map<String, Object> authenticate(String username, String password) throws Exception {
        // Ищем пользователя в таблице user
        Optional<User> user = userRepository.findByUsername(username);
        if (!user.isPresent() || !passwordEncoder.matches(password, user.get().getPasswordHash())) {
            throw new Exception("Invalid credentials");
        }

        Long userId = user.get().getId();

        // Проверяем в таблице lector_account
        if (lectorAccountRepository.findByUser_Id(userId).isPresent()) {
            Map<String, Object> result = new HashMap<>();
            result.put("userId", username);
            result.put("role", "LECTOR");
            result.put("id", userId);
            return result;
        }

        // Проверяем в таблице student_account
        if (studentAccountRepository.findByUser_Id(userId).isPresent()) {
            Map<String, Object> result = new HashMap<>();
            result.put("userId", username);
            result.put("role", "STUDENT");
            result.put("id", userId);
            return result;
        }

        throw new Exception("User role not found");
    }
}