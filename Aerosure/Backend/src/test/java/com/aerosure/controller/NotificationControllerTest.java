package com.aerosure.controller;

import com.aerosure.entity.Notification;
import com.aerosure.entity.User;
import com.aerosure.repository.UserRepository;
import com.aerosure.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
public class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private UserRepository userRepository;

    @Test
    @WithMockUser(username = "user1")
    void getMyNotifications_Success() throws Exception {
        User user = User.builder().username("user1").build();
        Notification n = Notification.builder().id(1L).message("Welcome").build();
        
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        when(notificationService.getNotificationsForUser(user)).thenReturn(Arrays.asList(n));

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Welcome"));
    }

    @Test
    void markAsRead_Success() throws Exception {
        mockMvc.perform(post("/api/notifications/1/read"))
                .andExpect(status().isOk());
    }
}
