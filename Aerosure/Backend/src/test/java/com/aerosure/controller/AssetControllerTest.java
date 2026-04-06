package com.aerosure.controller;

import com.aerosure.entity.AerospaceAsset;
import com.aerosure.service.AssetService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AssetController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AssetService assetService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerAsset_Success() throws Exception {
        AerospaceAsset asset = AerospaceAsset.builder()
                .model("Model X")
                .manufacturer("SpaceX")
                .serialNumber("SN1")
                .manufacturingYear(2022)
                .estimatedValue(1000000.0)
                .build();
        
        when(assetService.registerAsset(eq(1L), any(AerospaceAsset.class)))
                .thenReturn(asset);

        mockMvc.perform(post("/api/assets/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(asset)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Model X"));
    }

    @Test
    @WithMockUser(username = "pilot1")
    void getMyAssets_Success() throws Exception {
        AerospaceAsset asset = AerospaceAsset.builder().id(1L).model("Model X").build();
        when(assetService.getAssetsByCustomer("pilot1")).thenReturn(Arrays.asList(asset));

        // Note: MockMvc with addFilters=false will still have SecurityContext if WithMockUser is used
        // but the principal extraction in controller might need the actual Authentication object
        // In the controller: auth.getName() works with WithMockUser
        
        mockMvc.perform(get("/api/assets/my-assets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].model").value("Model X"));
    }
}
