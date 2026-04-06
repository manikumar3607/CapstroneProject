package com.aerosure.service;

import com.aerosure.entity.Customer;
import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import com.aerosure.repository.CustomerRepository;
import com.aerosure.repository.UserRepository;
import com.aerosure.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("testuser");
        mockUser.setPassword("encodedPassword");
        mockUser.setRole(Role.CUSTOMER);
    }

    @Test
    void login_Success() {
        UserDetails mockUserDetails = mock(UserDetails.class);
        
        when(userDetailsService.loadUserByUsername("testuser")).thenReturn(mockUserDetails);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(mockUser));
        when(jwtUtil.generateToken(mockUserDetails, "CUSTOMER")).thenReturn("mockJwtToken");

        String token = authService.login("testuser", "password123");

        assertEquals("mockJwtToken", token);
        verify(authenticationManager, times(1)).authenticate(any());
    }

    @Test
    void registerCustomer_Success() {
        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(2L);
            return u;
        });

        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            c.setId(10L);
            return c;
        });

        Customer result = authService.registerCustomer("newuser", "password123", "Acme Corp", "acme@example.com");

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("Acme Corp", result.getCompanyName());
        assertEquals("newuser", result.getUser().getUsername());
    }

    @Test
    void registerCustomer_UsernameExists_ThrowsException() {
        when(userRepository.findByUsername("existinguser")).thenReturn(Optional.of(mockUser));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            authService.registerCustomer("existinguser", "password", "Company", "email@example.com"));

        assertTrue(exception.getMessage().contains("Username is already taken"));
    }
}
