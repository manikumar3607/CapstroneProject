package com.aerosure.service;

import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import com.aerosure.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User createInternalUser(String username, String password, Role role) {
        if (role == Role.CUSTOMER) {
            throw new RuntimeException("Cannot create CUSTOMER role here");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already taken");
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();

        return userRepository.save(user);
    }

    public java.util.List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
    }

    public User updateUser(Long id, String username, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Protect ADMIN role: If user is currently an ADMIN, they must stay an ADMIN
        if (user.getRole() == Role.ADMIN && role != null && role != Role.ADMIN) {
            throw new RuntimeException("Cannot change Role of an ADMIN user.");
        }

        if (username != null && !username.isBlank()) {
            user.setUsername(username);
        }
        
        if (role != null) {
            if (role == Role.CUSTOMER) {
                throw new RuntimeException("Cannot set CUSTOMER role for internal users.");
            }
            user.setRole(role);
        }
        return userRepository.save(user);
    }
}

