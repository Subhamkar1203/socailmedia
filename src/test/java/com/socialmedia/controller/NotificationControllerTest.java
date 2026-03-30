package com.socialmedia.controller;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
@DisplayName("NotificationController Tests")
class NotificationControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private NotificationService notificationService;

        private NotificationResponseDTO sampleDTO;

        @BeforeEach
        void setUp() {
                sampleDTO = new NotificationResponseDTO(
                                1,
                                10,
                                "alice",
                                "A new notification from bob",
                                Timestamp.from(Instant.now()));
        }

        // ─────────────────────────────────────────────────────────────
        // GET /api/notifications/{userID}
        // ─────────────────────────────────────────────────────────────
        @Nested
        @DisplayName("GET /api/notifications/{userID} — getNotifications")
        class GetNotificationsTests {

                @Test
                @DisplayName("Returns 200 and list of notifications for a valid user")
                void getNotifications_validUser_returns200AndList() throws Exception {
                        when(notificationService.getNotifications(10)).thenReturn(List.of(sampleDTO));

                        mockMvc.perform(get("/api/notifications/10"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.length()").value(1))
                                        .andExpect(jsonPath("$[0].notificationID").value(1))
                                        .andExpect(jsonPath("$[0].userID").value(10))
                                        .andExpect(jsonPath("$[0].username").value("alice"))
                                        .andExpect(jsonPath("$[0].content").value("A new notification from bob"));

                        verify(notificationService, times(1)).getNotifications(10);
                }

                @Test
                @DisplayName("Returns 200 and empty list when user has no notifications")
                void getNotifications_noNotifications_returns200EmptyList() throws Exception {
                        when(notificationService.getNotifications(10)).thenReturn(Collections.emptyList());

                        mockMvc.perform(get("/api/notifications/10"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.length()").value(0));
                }

                @Test
                @DisplayName("Returns 200 and multiple notifications for a user")
                void getNotifications_multipleNotifications_returnsAll() throws Exception {
                        NotificationResponseDTO dto2 = new NotificationResponseDTO(
                                        2, 10, "alice", "Another notification", Timestamp.from(Instant.now()));

                        when(notificationService.getNotifications(10)).thenReturn(List.of(sampleDTO, dto2));

                        mockMvc.perform(get("/api/notifications/10"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.length()").value(2));
                }

                @Test
                @DisplayName("Returns 400 when service throws RuntimeException (user not found)")
                void getNotifications_userNotFound_returns400WithMessage() throws Exception {
                        when(notificationService.getNotifications(99))
                                        .thenThrow(new RuntimeException("User not found with ID: 99"));

                        mockMvc.perform(get("/api/notifications/99"))
                                        .andExpect(status().isBadRequest())
                                        .andExpect(content().string("User not found with ID: 99"));
                }

                @Test
                @DisplayName("Returns 500 when userID path variable is not a number (type mismatch handled by global handler)")
                void getNotifications_nonNumericUserId_returns500() throws Exception {
                        mockMvc.perform(get("/api/notifications/abc"))
                                        .andExpect(status().isInternalServerError());
                }
        }

        // ─────────────────────────────────────────────────────────────
        // DELETE /api/notifications/{id}/delete/{userID}
        // ─────────────────────────────────────────────────────────────
        @Nested
        @DisplayName("DELETE /api/notifications/{id}/delete/{userID} — deleteNotification")
        class DeleteNotificationTests {

                @Test
                @DisplayName("Returns 200 and success message on valid delete")
                void deleteNotification_validRequest_returns200AndMessage() throws Exception {
                        when(notificationService.deleteNotification(1, 10))
                                        .thenReturn("Notification 1 deleted successfully.");

                        mockMvc.perform(delete("/api/notifications/1/delete/10"))
                                        .andExpect(status().isOk())
                                        .andExpect(content().string("Notification 1 deleted successfully."));

                        verify(notificationService, times(1)).deleteNotification(1, 10);
                }

                @Test
                @DisplayName("Returns 400 when notification ID does not exist")
                void deleteNotification_notificationNotFound_returns400WithMessage() throws Exception {
                        when(notificationService.deleteNotification(999, 10))
                                        .thenThrow(new RuntimeException("Notification not found with ID: 999"));

                        mockMvc.perform(delete("/api/notifications/999/delete/10"))
                                        .andExpect(status().isBadRequest())
                                        .andExpect(content().string("Notification not found with ID: 999"));
                }

                @Test
                @DisplayName("Returns 400 when user is not the owner of the notification")
                void deleteNotification_unauthorizedUser_returns400WithMessage() throws Exception {
                        when(notificationService.deleteNotification(1, 99))
                                        .thenThrow(new RuntimeException(
                                                        "Unauthorized: Notification does not belong to user ID 99"));

                        mockMvc.perform(delete("/api/notifications/1/delete/99"))
                                        .andExpect(status().isBadRequest())
                                        .andExpect(content().string(
                                                        "Unauthorized: Notification does not belong to user ID 99"));
                }

                @Test
                @DisplayName("Returns 500 when notification ID path variable is not a number (type mismatch handled by global handler)")
                void deleteNotification_nonNumericNotificationId_returns500() throws Exception {
                        mockMvc.perform(delete("/api/notifications/abc/delete/10"))
                                        .andExpect(status().isInternalServerError());
                }

                @Test
                @DisplayName("Returns 500 when userID path variable is not a number (type mismatch handled by global handler)")
                void deleteNotification_nonNumericUserId_returns500() throws Exception {
                        mockMvc.perform(delete("/api/notifications/1/delete/abc"))
                                        .andExpect(status().isInternalServerError());
                }
        }
}