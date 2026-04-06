package com.aerosure.controller;

import com.aerosure.dto.LoginRequest;
import com.aerosure.dto.RegisterRequest;
import com.aerosure.entity.Customer;
import com.aerosure.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Customer> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.registerCustomer(
                request.username(), request.password(), request.companyName(), request.contactEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            return ResponseEntity.ok(java.util.Collections.singletonMap("token", authService.login(request.username(), request.password())));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Error: Invalid username or password!");
        }
    }
}
