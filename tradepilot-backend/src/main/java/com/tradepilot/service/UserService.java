package com.tradepilot.service;

import com.tradepilot.entity.User;
import com.tradepilot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Register
    public User register(User user) {
        user.setId(UUID.randomUUID());
        user.setBalance(100000.0);
        user.setCurrency("INR");
        return userRepository.save(user);
    }

    // Login
    public User login(String email, String password) {
    if(email == null || password == null) return null;
    Optional<User> optionalUser = userRepository.findByEmail(email);
    if(optionalUser.isPresent()) {
        User user = optionalUser.get();
        if(user.getPassword().equals(password)) return user;
    }
    return null;
}

    // Helper methods
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User save(User user) {
        return userRepository.save(user);
    }
}