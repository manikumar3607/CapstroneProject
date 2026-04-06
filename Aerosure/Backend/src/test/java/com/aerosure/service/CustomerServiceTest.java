package com.aerosure.service;

import com.aerosure.entity.Customer;
import com.aerosure.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer mockCustomer;

    @BeforeEach
    void setUp() {
        mockCustomer = Customer.builder()
                .id(1L)
                .companyName("AirCo")
                .build();
    }

    @Test
    void getCustomerById_Success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(mockCustomer));

        Customer result = customerService.getCustomerById(1L);

        assertEquals("AirCo", result.getCompanyName());
    }

    @Test
    void getCustomerById_ThrowsException_WhenNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> customerService.getCustomerById(1L));
    }

    @Test
    void getCustomerByUsername_Success() {
        when(customerRepository.findByUserUsername("pilot1")).thenReturn(Optional.of(mockCustomer));

        Customer result = customerService.getCustomerByUsername("pilot1");

        assertEquals("AirCo", result.getCompanyName());
    }
}
