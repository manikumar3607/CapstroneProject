package com.aerosure.controller;

import com.aerosure.dto.SubmitClaimRequest;
import com.aerosure.entity.Claim;
import com.aerosure.entity.ClaimStatus;
import com.aerosure.service.ClaimService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClaimController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClaimService claimService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void submitClaim_Success() throws Exception {
        SubmitClaimRequest request = new SubmitClaimRequest(1L, 5000.0, "Engine issues");
        Claim claim = Claim.builder().id(1L).claimAmount(5000.0).status(ClaimStatus.PENDING_ASSIGNMENT).build();
        
        when(claimService.submitClaim(anyLong(), anyDouble(), anyString())).thenReturn(claim);

        mockMvc.perform(post("/api/claims/submit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimAmount").value(5000.0));
    }

    @Test
    void uploadDocument_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", "content".getBytes());
        Claim claim = Claim.builder().id(1L).documentOriginalName("test.pdf").build();

        when(claimService.uploadDocument(eq(1L), any())).thenReturn(claim);

        mockMvc.perform(multipart("/api/claims/1/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentOriginalName").value("test.pdf"));
    }
}
