package com.chat.runner;

import com.chat.model.User;
import com.chat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class TestDataRunner implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        createTestUsers();
    }

    private void createTestUsers() {
        // Create testuser
        if (!userRepository.existsByUsername("testuser")) {
            User testUser = new User(
                    "testuser",
                    passwordEncoder.encode("password123"),
                    "test@example.com",
                    "Test User"
            );
            userRepository.save(testUser);
            System.out.println("✅ Test user created: testuser / password123");
        }

        // Create user1
        if (!userRepository.existsByUsername("user1")) {
            User user1 = new User(
                    "user1",
                    passwordEncoder.encode("password123"),
                    "user1@example.com",
                    "User One"
            );
            userRepository.save(user1);
            System.out.println("✅ Test user created: user1 / password123");
        }

        // Create user2
        if (!userRepository.existsByUsername("user2")) {
            User user2 = new User(
                    "user2",
                    passwordEncoder.encode("password123"),
                    "user2@example.com",
                    "User Two"
            );
            userRepository.save(user2);
            System.out.println("✅ Test user created: user2 / password123");
        }

        System.out.println("✅ All test users created successfully");
        System.out.println("👥 Available users: testuser, user1, user2");
        System.out.println("🔑 Password for all: password123");
    }
}