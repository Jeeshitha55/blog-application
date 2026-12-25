package com.example.blog.service;

import com.example.blog.dto.RegistrationRequest;
import com.example.blog.entity.User;
import com.example.blog.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(RegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        User user = new User();
        user.setName(request.getName());
        user.setUsername(request.getEmail());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()) );
        user.setRole("AUTHOR");

        User savedUser = userRepository.save(user);

//        System.out.println("========== REGISTRATION DEBUG ==========");
//        System.out.println("User saved successfully!");
//        System.out.println("User ID: " + savedUser.getId());
//        System.out.println("User Email: " + savedUser.getEmail());
//        System.out.println("User Role: " + savedUser.getRole());
//        System.out.println("========================================");

        return savedUser;
    }
}