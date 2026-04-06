package com.aerosure.controller;

import com.aerosure.dto.UserRequest;
import com.aerosure.entity.Role;
import com.aerosure.entity.User;
import com.aerosure.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllUsers_Success() throws Exception {
        User user = User.builder().id(1L).username("admin").role(Role.ADMIN).build();
        when(userService.getAllUsers()).thenReturn(Arrays.asList(user));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("admin"));
    }

    @Test
    void createInternalUser_Success() throws Exception {
        UserRequest request = new UserRequest("underwriter", "pass", Role.UNDERWRITER);
        User user = User.builder().id(2L).username("underwriter").role(Role.UNDERWRITER).build();
        
        when(userService.createInternalUser(anyString(), anyString(), any(Role.class))).thenReturn(user);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("underwriter"));
    }

    @Test
    void deleteUser_Success() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateUser_Success() throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("username", "newname");
        body.put("role", "CLAIMS_OFFICER");

        User user = User.builder().id(1L).username("newname").role(Role.CLAIMS_OFFICER).build();
        when(userService.updateUser(eq(1L), anyString(), any(Role.class))).thenReturn(user);

        mockMvc.perform(put("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("newname"));
    }
}
