package com.aerosure.controller;

import com.aerosure.dto.ReinsuranceRequest;
import com.aerosure.entity.Reinsurance;
import com.aerosure.service.ReinsuranceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReinsuranceController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ReinsuranceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReinsuranceService reinsuranceService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void addReinsurance_Success() throws Exception {
        ReinsuranceRequest request = new ReinsuranceRequest(1L, "Swiss Re", 25.0);
        Reinsurance r = Reinsurance.builder().id(1L).reinsurerName("Swiss Re").build();
        
        when(reinsuranceService.addReinsurance(anyLong(), anyString(), anyDouble())).thenReturn(r);

        mockMvc.perform(post("/api/reinsurances")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reinsurerName").value("Swiss Re"));
    }

    @Test
    void getAllReinsurances_Success() throws Exception {
        Reinsurance r = Reinsurance.builder().id(1L).reinsurerName("Swiss Re").build();
        when(reinsuranceService.getAllReinsurances()).thenReturn(Arrays.asList(r));

        mockMvc.perform(get("/api/reinsurances"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reinsurerName").value("Swiss Re"));
    }
}
