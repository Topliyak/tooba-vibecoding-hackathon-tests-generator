package com.example.eduplatform.service;

import com.example.eduplatform.model.Users;
import com.example.eduplatform.repository.UserRepository;
import com.example.eduplatform.repository.LectorAccountRepository;
import com.example.eduplatform.repository.StudentAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LectorAccountRepository lectorAccountRepository;

    @Autowired
    private StudentAccountRepository studentAccountRepository;

    // Без PasswordEncoder: сравнение пароля в открытом виде
    public Map<String, Object> authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null) {
            throw new BadCredentialsException("Empty username or password");
        }

        Users user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Сравнение пароля напрямую (plain text)
        if (!password.equals(user.getPasswordHash())) {
            throw new BadCredentialsException("Bad credentials");
        }

        Long userId = user.getId();

        Map<String, Object> result = new HashMap<>();
        result.put("id", userId);
        result.put("username", user.getUsername());

        if (lectorAccountRepository.findByUsers_Id(userId).isPresent()) {
            result.put("role", "LECTOR");
            result.put("userId", userId);
            return result;
        }

        if (studentAccountRepository.findByUsers_Id(userId).isPresent()) {
            result.put("role", "STUDENT");
            result.put("userId", userId);
            return result;
        }

        throw new InsufficientAuthenticationException("Role not found");
    }
}