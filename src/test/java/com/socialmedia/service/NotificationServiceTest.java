package com.socialmedia.service;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.entity.Notification;
import com.socialmedia.entity.User;
import com.socialmedia.exception.UserNotFoundException;
import com.socialmedia.repository.NotificationRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
@DisplayName("NotificationService Tests")
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    private User alice;
    private User bob;

    @BeforeEach
    void setUp() {
        alice = new User();
        alice.setUserID(1);
        alice.setUsername("alice");

        bob = new User();
        bob.setUserID(2);
        bob.setUsername("bob");
    }
    @Nested
    @DisplayName("createNotification()")
    class CreateNotificationTests {

        @Test
        @DisplayName("Successfully creates and saves a notification for a valid user")
        void createNotification_validUser_savesNotification() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(notificationRepository.findMaxNotificationId()).thenReturn(5);

            notificationService.createNotification(1, "You have a new message");

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).save(captor.capture());

            Notification saved = captor.getValue();
            assertThat(saved.getNotificationID()).isEqualTo(6);
            assertThat(saved.getUser()).isEqualTo(alice);
            assertThat(saved.getContent()).isEqualTo("You have a new message");
            assertThat(saved.getTimestamp()).isNotNull();
        }

        @Test
        @DisplayName("Assigns notificationID = 1 when table is empty (maxId is null)")
        void createNotification_emptyTable_assignsIdOne() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(notificationRepository.findMaxNotificationId()).thenReturn(null);

            notificationService.createNotification(1, "First notification");

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).save(captor.capture());
            assertThat(captor.getValue().getNotificationID()).isEqualTo(1);
        }

        @Test
        @DisplayName("Assigns notificationID = maxId + 1 when table is non-empty")
        void createNotification_nonEmptyTable_incrementsId() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(notificationRepository.findMaxNotificationId()).thenReturn(42);

            notificationService.createNotification(1, "Hello");

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).save(captor.capture());
            assertThat(captor.getValue().getNotificationID()).isEqualTo(43);
        }

        @Test
        @DisplayName("Sets a non-null timestamp on the saved notification")
        void createNotification_setsTimestamp() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(notificationRepository.findMaxNotificationId()).thenReturn(null);

            notificationService.createNotification(1, "msg");

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).save(captor.capture());
            assertThat(captor.getValue().getTimestamp()).isNotNull();
        }

        @Test
        @DisplayName("Throws UserNotFoundException when userId does not exist")
        void createNotification_userNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(99)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> notificationService.createNotification(99, "msg"))
                    .isInstanceOf(UserNotFoundException.class);

            verify(notificationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Saves notification with exact content string provided")
        void createNotification_contentStoredExactly() {
            String content = "A new notification from alice";
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(notificationRepository.findMaxNotificationId()).thenReturn(null);

            notificationService.createNotification(2, content);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).save(captor.capture());
            assertThat(captor.getValue().getContent()).isEqualTo(content);
        }

        @Test
        @DisplayName("Does not save when userRepository throws an exception")
        void createNotification_repoThrows_doesNotSave() {
            when(userRepository.findById(1)).thenThrow(new RuntimeException("DB down"));

            assertThatThrownBy(() -> notificationService.createNotification(1, "msg"))
                    .isInstanceOf(RuntimeException.class);

            verify(notificationRepository, never()).save(any());
        }
    }
    @Nested
    @DisplayName("getNotifications()")
    class GetNotificationsTests {

        @Test
        @DisplayName("Returns list of DTOs ordered by timestamp desc for a valid user")
        void getNotifications_validUser_returnsMappedDTOs() {
            Notification n1 = buildNotification(1, alice, "First msg");
            Notification n2 = buildNotification(2, alice, "Second msg");

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(notificationRepository.findByUserOrderByTimestampDesc(alice))
                    .thenReturn(List.of(n2, n1));

            List<NotificationResponseDTO> result = notificationService.getNotifications(1);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getNotificationID()).isEqualTo(2);
            assertThat(result.get(1).getNotificationID()).isEqualTo(1);
        }

        @Test
        @DisplayName("Returns empty list when user has no notifications")
        void getNotifications_noNotifications_returnsEmptyList() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(notificationRepository.findByUserOrderByTimestampDesc(alice))
                    .thenReturn(Collections.emptyList());

            List<NotificationResponseDTO> result = notificationService.getNotifications(1);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Throws RuntimeException when userId does not exist")
        void getNotifications_userNotFound_throwsRuntimeException() {
            when(userRepository.findById(99)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> notificationService.getNotifications(99))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("99");

            verify(notificationRepository, never()).findByUserOrderByTimestampDesc(any());
        }

        @Test
        @DisplayName("Maps all DTO fields correctly")
        void getNotifications_correctDTOMapping() {
            Notification n = buildNotification(7, alice, "Test content");

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(notificationRepository.findByUserOrderByTimestampDesc(alice))
                    .thenReturn(List.of(n));

            List<NotificationResponseDTO> result = notificationService.getNotifications(1);

            NotificationResponseDTO dto = result.get(0);
            assertThat(dto.getNotificationID()).isEqualTo(7);
            assertThat(dto.getUserID()).isEqualTo(1);
            assertThat(dto.getUsername()).isEqualTo("alice");
            assertThat(dto.getContent()).isEqualTo("Test content");
            assertThat(dto.getTimestamp()).isNotNull();
        }

        @Test
        @DisplayName("Passes correct User object to repository")
        void getNotifications_passesCorrectUserToRepo() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(notificationRepository.findByUserOrderByTimestampDesc(alice))
                    .thenReturn(Collections.emptyList());

            notificationService.getNotifications(1);

            verify(notificationRepository).findByUserOrderByTimestampDesc(alice);
        }
    }

    @Nested
    @DisplayName("deleteNotification()")
    class DeleteNotificationTests {

        @Test
        @DisplayName("Successfully deletes notification and returns success message")
        void deleteNotification_validOwner_deletesAndReturnsMessage() {
            Notification n = buildNotification(1, alice, "Some msg");
            when(notificationRepository.findById(1)).thenReturn(Optional.of(n));

            String result = notificationService.deleteNotification(1, 1);

            assertThat(result).isEqualTo("Notification 1 deleted successfully.");
            verify(notificationRepository).delete(n);
        }

        @Test
        @DisplayName("Calls repository.delete with the correct Notification object")
        void deleteNotification_callsRepoDeleteWithCorrectObject() {
            Notification n = buildNotification(1, alice, "Msg");
            when(notificationRepository.findById(1)).thenReturn(Optional.of(n));

            notificationService.deleteNotification(1, 1);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).delete(captor.capture());
            assertThat(captor.getValue().getNotificationID()).isEqualTo(1);
        }

        @Test
        @DisplayName("Throws RuntimeException when notification ID does not exist")
        void deleteNotification_notificationNotFound_throwsRuntimeException() {
            when(notificationRepository.findById(999)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> notificationService.deleteNotification(999, 1))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("999");

            verify(notificationRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Throws RuntimeException when userID does not own the notification")
        void deleteNotification_unauthorizedUser_throwsRuntimeException() {
            Notification n = buildNotification(1, alice, "Msg");
            when(notificationRepository.findById(1)).thenReturn(Optional.of(n));

            assertThatThrownBy(() -> notificationService.deleteNotification(1, 99))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Unauthorized")
                    .hasMessageContaining("99");

            verify(notificationRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Does not delete when notification belongs to a different user")
        void deleteNotification_wrongUser_noDeletion() {
            Notification n = buildNotification(1, bob, "Bob's msg");
            when(notificationRepository.findById(1)).thenReturn(Optional.of(n));

            assertThatThrownBy(() -> notificationService.deleteNotification(1, 1))
                    .isInstanceOf(RuntimeException.class);

            verify(notificationRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Success message includes the correct notification ID")
        void deleteNotification_returnMessageContainsId() {
            Notification n = buildNotification(42, alice, "Msg");
            when(notificationRepository.findById(42)).thenReturn(Optional.of(n));

            String result = notificationService.deleteNotification(42, 1);

            assertThat(result).contains("42");
        }

        @Test
        @DisplayName("Owner can delete their own notification — boundary: userID matches exactly")
        void deleteNotification_ownerIdMatchesExactly_succeeds() {
            Notification n = buildNotification(5, bob, "Bob's msg");
            when(notificationRepository.findById(5)).thenReturn(Optional.of(n));

            assertThatCode(() -> notificationService.deleteNotification(5, 2))
                    .doesNotThrowAnyException();
        }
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