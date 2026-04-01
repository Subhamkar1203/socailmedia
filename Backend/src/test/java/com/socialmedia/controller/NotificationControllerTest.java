package com.socialmedia.controller;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private NotificationService notificationService;

        private NotificationResponseDTO sampleDTO;

        @BeforeEach
        void setUp() {
                sampleDTO = new NotificationResponseDTO(1, 1, "alice", "New message from bob",
                                Timestamp.from(Instant.now()));
        }

        @Test
        void getNotifications_validUser_returnsList() throws Exception {
                when(notificationService.getNotifications(1)).thenReturn(List.of(sampleDTO));

                mockMvc.perform(get("/api/notifications/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].username").value("alice"));
        }

        @Test
        void getNotifications_noNotifications_returnsEmptyList() throws Exception {
                when(notificationService.getNotifications(1)).thenReturn(Collections.emptyList());

                mockMvc.perform(get("/api/notifications/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void getNotifications_userNotFound_returns400() throws Exception {
                when(notificationService.getNotifications(99))
                                .thenThrow(new RuntimeException("User not found with ID: 99"));

                mockMvc.perform(get("/api/notifications/99"))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("User not found with ID: 99"));
        }

        @Test
        void deleteNotification_valid_returns200() throws Exception {
                when(notificationService.deleteNotification(1, 1)).thenReturn("Notification 1 deleted successfully.");

                mockMvc.perform(delete("/api/notifications/1/delete/1"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Notification 1 deleted successfully."));
        }

        @Test
        void deleteNotification_notFound_returns400() throws Exception {
                when(notificationService.deleteNotification(999, 1))
                                .thenThrow(new RuntimeException("Notification not found with ID: 999"));

                mockMvc.perform(delete("/api/notifications/999/delete/1"))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("Notification not found with ID: 999"));
        }

        @Test
        void deleteNotification_unauthorized_returns400() throws Exception {
                when(notificationService.deleteNotification(1, 99)).thenThrow(
                                new RuntimeException("Unauthorized: Notification does not belong to user ID 99"));

                mockMvc.perform(delete("/api/notifications/1/delete/99"))
                                .andExpect(status().isBadRequest());
        }
}