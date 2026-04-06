package com.aerosure.controller;

import com.aerosure.dto.UserRequest;
import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import com.aerosure.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> createInternalUser(@RequestBody UserRequest request) {
        return ResponseEntity.ok(userService.createInternalUser(
                request.username(), request.password(), request.role()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<java.util.List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> updateUser(@PathVariable("id") Long id, @RequestBody Map<String, String> body) {
        String username = body.get("username");
        Role role = body.get("role") != null ? Role.valueOf(body.get("role")) : null;
        return ResponseEntity.ok(userService.updateUser(id, username, role));
    }
}

