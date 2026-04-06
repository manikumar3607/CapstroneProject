package com.aerosure.service;

import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import com.aerosure.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User adminUser;
    private User customerUser;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1L)
                .username("admin")
                .password("encodedPassword")
                .role(Role.ADMIN)
                .build();

        customerUser = User.builder()
                .id(2L)
                .username("customer")
                .password("encodedPassword")
                .role(Role.CUSTOMER)
                .build();
    }

    @Test
    void createInternalUser_Success() {
        when(userRepository.findByUsername("newunderwriter")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createInternalUser("newunderwriter", "password123", Role.UNDERWRITER);

        assertNotNull(result);
        assertEquals("newunderwriter", result.getUsername());
        assertEquals(Role.UNDERWRITER, result.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createInternalUser_ThrowsException_ForCustomerRole() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            userService.createInternalUser("customer", "password", Role.CUSTOMER));
        
        assertEquals("Cannot create CUSTOMER role here", exception.getMessage());
    }

    @Test
    void createInternalUser_ThrowsException_IfUsernameTaken() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            userService.createInternalUser("admin", "password", Role.UNDERWRITER));
        
        assertEquals("Username already taken", exception.getMessage());
    }

    @Test
    void updateUser_Success() {
        User underwriter = User.builder().id(3L).username("oldname").role(Role.UNDERWRITER).build();
        when(userRepository.findById(3L)).thenReturn(Optional.of(underwriter));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(3L, "newname", Role.CLAIMS_OFFICER);

        assertEquals("newname", result.getUsername());
        assertEquals(Role.CLAIMS_OFFICER, result.getRole());
    }

    @Test
    void updateUser_ThrowsException_WhenChangingAdminRole() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(adminUser));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            userService.updateUser(1L, "admin", Role.UNDERWRITER));
        
        assertEquals("Cannot change Role of an ADMIN user.", exception.getMessage());
    }

    @Test
    void deleteUser_Success() {
        when(userRepository.existsById(2L)).thenReturn(true);

        userService.deleteUser(2L);

        verify(userRepository, times(1)).deleteById(2L);
    }
}
