package com.aerosure.controller;

import com.aerosure.entity.PolicyProduct;
import com.aerosure.service.PolicyProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PolicyProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PolicyProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolicyProductService policyProductService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPolicyProduct_Success() throws Exception {
        PolicyProduct product = PolicyProduct.builder().id(1L).name("Hull").build();
        when(policyProductService.createPolicyProduct(any())).thenReturn(product);

        mockMvc.perform(post("/api/policy-products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hull"));
    }

    @Test
    void toggleStatus_Success() throws Exception {
        PolicyProduct product = PolicyProduct.builder().id(1L).active(false).build();
        when(policyProductService.toggleStatus(anyLong())).thenReturn(product);

        mockMvc.perform(patch("/api/policy-products/1/toggle-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
