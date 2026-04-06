package com.aerosure.service;

import com.aerosure.entity.Customer;
import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import com.aerosure.repository.CustomerRepository;
import com.aerosure.repository.UserRepository;
import com.aerosure.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String login(String username, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        User user = userRepository.findByUsername(username).orElseThrow();
        return jwtUtil.generateToken(userDetails, user.getRole().name());
    }

    public Customer registerCustomer(String username, String password, String companyName, String contactEmail) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username is already taken");
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(Role.CUSTOMER)
                .build();

        user = userRepository.save(user);

        Customer customer = Customer.builder()
                .companyName(companyName)
                .contactEmail(contactEmail)
                .user(user)
                .build();

        return customerRepository.save(customer);
    }
}
