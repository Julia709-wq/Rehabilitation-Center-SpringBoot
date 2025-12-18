package com.example.demo.config;

import com.example.demo.model.Role;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;


@Component
public class AppInitializer {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init(){
        createUserIfNotExists("admin@example.com", "admin00", Role.ADMIN);
        createUserIfNotExists("manager@example.com", "manager11", Role.MANAGER);
        createUserIfNotExists("user@example.com", "user22", Role.DOCTOR);
    }

    private void createUserIfNotExists(String email, String rawPassword, Role role) {
        if (!userRepository.existsByEmail(email)) {
            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setRole(role);
            userRepository.save(user);
            System.out.println("Создан пользователь " + role + ": " + email);
        }
    }
}
