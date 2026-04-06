package com.aerosure.controller;

import com.aerosure.entity.Customer;
import com.aerosure.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
public class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Test
    void getAllCustomers_Success() throws Exception {
        Customer c = Customer.builder().id(1L).companyName("AirCo").build();
        when(customerService.getAllCustomers()).thenReturn(Arrays.asList(c));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].companyName").value("AirCo"));
    }

    @Test
    @WithMockUser(username = "pilot1")
    void getCurrentCustomer_Success() throws Exception {
        Customer c = Customer.builder().id(1L).companyName("AirCo").build();
        when(customerService.getCustomerByUsername("pilot1")).thenReturn(c);

        mockMvc.perform(get("/api/customers/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("AirCo"));
    }
}
