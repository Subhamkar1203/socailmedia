package com.socialmedia.controller;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {

        @Mock
        private NotificationService notificationService;

        private NotificationController notificationController;
        private NotificationResponseDTO sampleDTO;

        @BeforeEach
        void setUp() {
                notificationController = new NotificationController();
                ReflectionTestUtils.setField(notificationController, "notificationService", notificationService);

                sampleDTO = new NotificationResponseDTO(
                                1,
                                1,
                                "alice",
                                "New message from bob",
                                Timestamp.from(Instant.now()));
        }

        @Test
        void getNotifications_returnsNonEmptyList() {
                when(notificationService.getNotifications(1)).thenReturn(List.of(sampleDTO));

                ResponseEntity<?> response = notificationController.getNotifications(1);
                List<?> result = (List<?>) response.getBody();

                assertTrue(response.getStatusCode().is2xxSuccessful());
                assertFalse(result.isEmpty());
                assertTrue(((NotificationResponseDTO) result.get(0)).getUsername().equals("alice"));
        }

        @Test
        void getLatestNotifications_returnsEmptyList() {
                when(notificationService.getLatestNotifications(1)).thenReturn(List.of());

                ResponseEntity<?> response = notificationController.getLatestNotifications(1);
                List<?> result = (List<?>) response.getBody();

                assertTrue(response.getStatusCode().is2xxSuccessful());
                assertTrue(result.isEmpty());
        }

        @Test
        void getNotificationCount_returnsPositiveCount() {
                when(notificationService.getNotificationCount(1)).thenReturn(3L);

                ResponseEntity<?> response = notificationController.getNotificationCount(1);

                assertTrue(response.getStatusCode().is2xxSuccessful());
                assertTrue((Long) response.getBody() > 0);
        }

        @Test
        void createNotification_returnsCreatedNotification() {
                when(notificationService.createNotificationResponse(1, "Welcome")).thenReturn(sampleDTO);

                ResponseEntity<?> response = notificationController.createNotification(1, "Welcome");
                NotificationResponseDTO result = (NotificationResponseDTO) response.getBody();

                assertTrue(response.getStatusCode().is2xxSuccessful());
                assertFalse(result.getContent().isEmpty());
                assertTrue(result.getUserID().equals(1));
        }

        @Test
        void createNotification_invalidUser_returnsBadRequest() {
                when(notificationService.createNotificationResponse(99, "Welcome"))
                                .thenThrow(new RuntimeException("User not found"));

                ResponseEntity<?> response = notificationController.createNotification(99, "Welcome");

                assertTrue(response.getStatusCode().is4xxClientError());
                assertFalse(String.valueOf(response.getBody()).isEmpty());
        }
}
