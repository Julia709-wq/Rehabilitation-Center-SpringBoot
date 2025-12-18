package com.example.demo.service;

import com.example.demo.model.Role;
import com.example.demo.repository.UserRepository;
import com.example.demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;


@Service
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public boolean register(User user) {
        if (user == null || user.getEmail() == null) {
            return false;
        }
        // нормализуем email (обрезаем пробелы и приводим к нижнему регистру)
        user.setEmail(user.getEmail().trim().toLowerCase());
        if (userRepository.existsByEmail(user.getEmail())) {
            return false;
        }
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userRepository.save(user);
        return true;
    }

    @Override
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User save(User user) {
        if (user.getId() != null) {
            User current = userRepository.findById(user.getId()).orElse(null);
            if (current != null) {
                String incoming = user.getPassword();
                // нормализуем email при изменении
                if (user.getEmail() != null) {
                    user.setEmail(user.getEmail().trim().toLowerCase());
                }
                if (incoming == null || incoming.isBlank()|| incoming.equals(current.getPassword())) {
                    user.setPassword(current.getPassword());
                } else {
                    user.setPassword(passwordEncoder.encode(incoming));
                }
            } else {
                if (user.getPassword() != null && !user.getPassword().isBlank()) {
                    user.setPassword(passwordEncoder.encode(user.getPassword()));
                }
                if (user.getEmail() != null) {
                    user.setEmail(user.getEmail().trim().toLowerCase());
                }
            }
        } else {
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            if (user.getEmail() != null) {
                user.setEmail(user.getEmail().trim().toLowerCase());
            }
        }
        return userRepository.save(user);
    }

    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public void updateUserRole(Long id, String role) {
        User user = findById(id);
        user.setRole(Role.valueOf(role));
        userRepository.save(user);
    }
}
