package com.example.demo.service;

import org.springframework.stereotype.Service;
import com.example.demo.model.User;
import java.util.List;


@Service
public interface UserService {
    boolean register(User user);
    boolean emailExists(String email);

    List<User> findAll();

    User findById(Long id);

    User save(User user);

    void deleteById(Long id);
    void updateUserRole(Long id, String role);
}
