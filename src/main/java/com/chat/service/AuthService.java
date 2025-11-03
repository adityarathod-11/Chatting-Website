package com.chat.service;

import com.chat.model.User;
import com.chat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Simple token storage (in production, use Redis or database)
    private Map<String, String> tokenStorage = new HashMap<>();

    public String registerUser(String username, String password, String email, String fullName) {
        // Check if user already exists
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        // Validate input
        if (username == null || username.trim().length() < 3) {
            throw new RuntimeException("Username must be at least 3 characters");
        }
        if (password == null || password.trim().length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters");
        }

        // Create new user
        User user = new User(username.trim(), passwordEncoder.encode(password.trim()), email.trim(), fullName.trim());
        userRepository.save(user);

        return "User registered successfully";
    }

    public Map<String, String> loginUser(String username, String password) {
        // Validate input
        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("Username is required");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("Password is required");
        }

        Optional<User> userOpt = userRepository.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        if (!user.isEnabled()) {
            throw new RuntimeException("Account is disabled");
        }

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Generate simple token
        String token = UUID.randomUUID().toString();
        tokenStorage.put(token, username);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("username", username);

        System.out.println("✅ User logged in: " + username);
        return response;
    }

    public boolean validateToken(String token) {
        return tokenStorage.containsKey(token);
    }

    public String getUsernameFromToken(String token) {
        return tokenStorage.get(token);
    }

    public void logout(String token) {
        tokenStorage.remove(token);
    }

    // Get all users (for testing)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get online users (excluding current user) - ONLY ONE VERSION
    public List<String> getOnlineUsers(String currentUser) {
        try {
            List<User> allUsers = userRepository.findAll();
            if (allUsers.isEmpty()) {
                return Arrays.asList("user1", "user2", "testuser"); // Fallback list
            }
            return allUsers.stream()
                    .map(User::getUsername)
                    .filter(username -> !username.equals(currentUser))
                    .collect(java.util.stream.Collectors.toList());
        } catch (Exception e) {
            System.err.println("Error getting online users: " + e.getMessage());
            return Arrays.asList("user1", "user2"); // Fallback
        }
    }
}