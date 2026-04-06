package com.aerosure.controller;

import com.aerosure.dto.PolicyDTO;
import com.aerosure.entity.PolicyStatus;
import com.aerosure.entity.PaymentFrequency;
import com.aerosure.service.PolicyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PolicyController.class)
@AutoConfigureMockMvc(addFilters = false)
public class PolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolicyService policyService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllPolicies_Success() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        PolicyDTO dto = new PolicyDTO(
                1L, 1L, "Boeing", "Boeing Corp", "SN1", 2020, 100000.0,
                1L, "Standard Product", 1.5, 500000.0, 1000000.0, 5000.0, 12,
                1.0, 7500.0, PolicyStatus.ACTIVE, true, PaymentFrequency.ANNUAL,
                0.0, 7500.0, now, now.plusYears(1), null,
                1L, "underwriter1", "underwriter1", 1L, "AirCo"
        );
        
        when(policyService.getAllPoliciesAsDTO()).thenReturn(Arrays.asList(dto));

        mockMvc.perform(get("/api/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assetModel").value("Boeing"));
    }
}
