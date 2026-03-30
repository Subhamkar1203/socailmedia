package com.socialmedia.service;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.entity.Notification;
import com.socialmedia.entity.User;
import com.socialmedia.exception.UserNotFoundException;
import com.socialmedia.repository.NotificationRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private User alice;

    @BeforeEach
    void setUp() {
        alice = new User();
        alice.setUserID(1);
        alice.setUsername("alice");
    }

    @Test
    void createNotification_valid_savesWithCorrectFields() {
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(notificationRepository.findMaxNotificationId()).thenReturn(5);

        notificationService.createNotification(1, "You have a new message");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());

        assertThat(captor.getValue().getNotificationID()).isEqualTo(6);
        assertThat(captor.getValue().getContent()).isEqualTo("You have a new message");
        assertThat(captor.getValue().getTimestamp()).isNotNull();
    }

    @Test
    void createNotification_emptyTable_assignsIdOne() {
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(notificationRepository.findMaxNotificationId()).thenReturn(null);

        notificationService.createNotification(1, "First");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getNotificationID()).isEqualTo(1);
    }

    @Test
    void createNotification_userNotFound_throws() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.createNotification(99, "msg"))
                .isInstanceOf(UserNotFoundException.class);

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void getNotifications_validUser_returnsMappedDTOs() {
        Notification n = buildNotification(1, alice, "Hello");
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(notificationRepository.findByUserOrderByTimestampDesc(alice)).thenReturn(List.of(n));

        List<NotificationResponseDTO> result = notificationService.getNotifications(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getContent()).isEqualTo("Hello");
        assertThat(result.get(0).getUsername()).isEqualTo("alice");
    }

    @Test
    void getNotifications_noNotifications_returnsEmptyList() {
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(notificationRepository.findByUserOrderByTimestampDesc(alice)).thenReturn(Collections.emptyList());

        assertThat(notificationService.getNotifications(1)).isEmpty();
    }

    @Test
    void getNotifications_userNotFound_throws() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.getNotifications(99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteNotification_valid_deletesAndReturnsMessage() {
        Notification n = buildNotification(1, alice, "Hello");
        when(notificationRepository.findById(1)).thenReturn(Optional.of(n));

        String result = notificationService.deleteNotification(1, 1);

        assertThat(result).isEqualTo("Notification 1 deleted successfully.");
        verify(notificationRepository).delete(n);
    }

    @Test
    void deleteNotification_notFound_throws() {
        when(notificationRepository.findById(999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.deleteNotification(999, 1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("999");

        verify(notificationRepository, never()).delete(any());
    }

    @Test
    void deleteNotification_unauthorized_throws() {
        Notification n = buildNotification(1, alice, "Hello");
        when(notificationRepository.findById(1)).thenReturn(Optional.of(n));

        assertThatThrownBy(() -> notificationService.deleteNotification(1, 99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Unauthorized");

        verify(notificationRepository, never()).delete(any());
    }

    private Notification buildNotification(Integer id, User user, String content) {
        Notification n = new Notification();
        n.setNotificationID(id);
        n.setUser(user);
        n.setContent(content);
        n.setTimestamp(Timestamp.from(Instant.now()));
        return n;
    }
}