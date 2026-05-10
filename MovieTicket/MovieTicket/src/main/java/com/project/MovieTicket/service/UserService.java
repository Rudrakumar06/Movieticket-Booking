package com.project.MovieTicket.service;

import com.project.MovieTicket.entity.User;
import com.project.MovieTicket.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository repo;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository repo, PasswordEncoder passwordEncoder) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(User user) {
        validateUser(user);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        String role = user.getRole();
        if (role != null) {
            role = role.trim().toUpperCase();
            if (role.startsWith("ROLE_")) {
                role = role.substring(5);
            }
            if (!role.equals("MANAGER") && !role.equals("BUYER")) {
                throw new IllegalArgumentException("Role must be MANAGER or BUYER");
            }
            user.setRole(role);
        }

        return repo.save(user);
    }

    private void validateUser(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (repo.existsByUsernameIgnoreCase(user.getUsername().trim())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (repo.existsByEmailIgnoreCase(user.getEmail().trim())) {
            throw new IllegalArgumentException("Email already exists");
        }

        user.setUsername(user.getUsername().trim());
        user.setEmail(user.getEmail().trim());
    }


    public User findByEmail(String email) {
        return repo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
    }
    public User findByUsername(String username) {
        return repo.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found with username: " + username));
    }
}
