package com.aerosure.service;

import com.aerosure.entity.Notification;
import com.aerosure.entity.User;
import com.aerosure.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).username("testuser").build();
    }

    @Test
    void createNotification_Success() {
        notificationService.createNotification(testUser, "Test Message", "INFO");

        verify(notificationRepository, times(1)).save(any(Notification.class));
    }

    @Test
    void getUnreadNotificationsForUser_ReturnsList() {
        Notification n1 = Notification.builder().id(1L).message("M1").isRead(false).build();
        when(notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(testUser))
            .thenReturn(Arrays.asList(n1));

        List<Notification> result = notificationService.getUnreadNotificationsForUser(testUser);

        assertEquals(1, result.size());
        assertFalse(result.get(0).getIsRead());
    }

    @Test
    void markAsRead_Success() {
        Notification n1 = Notification.builder().id(10L).message("M1").isRead(false).build();
        when(notificationRepository.findById(10L)).thenReturn(Optional.of(n1));

        notificationService.markAsRead(10L);

        assertTrue(n1.getIsRead());
        verify(notificationRepository, times(1)).save(n1);
    }
}
