package com.socialmedia.service;

import com.socialmedia.dto.MessageDTO;
import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.entity.Message;
import com.socialmedia.entity.User;
import com.socialmedia.exception.*;
import com.socialmedia.repository.MessageRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.impl.MessageServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MessageService Tests")
class MessageServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private MessageServiceImpl messageService;

    private User alice;
    private User bob;
    private MessageRequestDTO validRequest;

    @BeforeEach
    void setUp() {
        alice = new User();
        alice.setUserID(1);
        alice.setUsername("alice");

        bob = new User();
        bob.setUserID(2);
        bob.setUsername("bob");

        validRequest = new MessageRequestDTO();
        validRequest.setSenderId(1);
        validRequest.setReceiverId(2);
        validRequest.setContent("Hello, Bob!");
    }

    @Nested
    @DisplayName("sendMessage()")
    class SendMessageTests {

        @Test
        @DisplayName("Successfully sends a message and returns correct DTO")
        void sendMessage_validRequest_returnsDTO() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMaxMessageId()).thenReturn(1000005);

            Message saved = buildMessage(1000006, alice, bob, "Hello, Bob!");
            when(messageRepository.save(any(Message.class))).thenReturn(saved);

            MessageDTO result = messageService.sendMessage(validRequest);

            assertThat(result).isNotNull();
            assertThat(result.getMessageId()).isEqualTo(1000006);
            assertThat(result.getSenderId()).isEqualTo(1);
            assertThat(result.getSenderUsername()).isEqualTo("alice");
            assertThat(result.getReceiverId()).isEqualTo(2);
            assertThat(result.getReceiverUsername()).isEqualTo("bob");
            assertThat(result.getContent()).isEqualTo("Hello, Bob!");
            assertThat(result.isMine()).isTrue();
        }

        @Test
        @DisplayName("Generates messageID = 1000001 when table is empty (maxId is null)")
        void sendMessage_emptyTable_generatesFirstId() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMaxMessageId()).thenReturn(null);

            Message saved = buildMessage(1000001, alice, bob, "Hello, Bob!");
            when(messageRepository.save(any(Message.class))).thenReturn(saved);

            messageService.sendMessage(validRequest);

            ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
            verify(messageRepository).save(captor.capture());
            assertThat(captor.getValue().getMessageID()).isEqualTo(1000001);
        }

        @Test
        @DisplayName("Generates messageID = maxId + 1 when table is non-empty")
        void sendMessage_nonEmptyTable_incrementsId() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMaxMessageId()).thenReturn(1000010);

            Message saved = buildMessage(1000011, alice, bob, "Hello, Bob!");
            when(messageRepository.save(any(Message.class))).thenReturn(saved);

            messageService.sendMessage(validRequest);

            ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
            verify(messageRepository).save(captor.capture());
            assertThat(captor.getValue().getMessageID()).isEqualTo(1000011);
        }

        @Test
        @DisplayName("Trims whitespace from message content before saving")
        void sendMessage_contentWithWhitespace_trimsSaved() {
            validRequest.setContent("  Hello, Bob!  ");

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMaxMessageId()).thenReturn(1000001);

            Message saved = buildMessage(1000002, alice, bob, "Hello, Bob!");
            when(messageRepository.save(any(Message.class))).thenReturn(saved);

            messageService.sendMessage(validRequest);

            ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
            verify(messageRepository).save(captor.capture());
            assertThat(captor.getValue().getMessageText()).isEqualTo("Hello, Bob!");
        }

        @Test
        @DisplayName("Sends a notification to the receiver after successful send")
        void sendMessage_success_sendsNotificationToReceiver() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMaxMessageId()).thenReturn(1000001);

            Message saved = buildMessage(1000002, alice, bob, "Hello, Bob!");
            when(messageRepository.save(any(Message.class))).thenReturn(saved);

            messageService.sendMessage(validRequest);

            verify(notificationService, times(1))
                    .createNotification(eq(2), contains("alice"));
        }

        @Test
        @DisplayName("Throws SelfMessageException when sender equals receiver")
        void sendMessage_senderEqualsReceiver_throwsSelfMessageException() {
            validRequest.setReceiverId(1);

            assertThatThrownBy(() -> messageService.sendMessage(validRequest))
                    .isInstanceOf(SelfMessageException.class);

            verifyNoInteractions(userRepository, messageRepository, notificationService);
        }

        @Test
        @DisplayName("Throws EmptyMessageException when content is null")
        void sendMessage_nullContent_throwsEmptyMessageException() {
            validRequest.setContent(null);

            assertThatThrownBy(() -> messageService.sendMessage(validRequest))
                    .isInstanceOf(EmptyMessageException.class);

            verifyNoInteractions(userRepository, messageRepository, notificationService);
        }

        @ParameterizedTest(name = "content=\"{0}\"")
        @ValueSource(strings = { "", " ", "   ", "\t", "\n" })
        @DisplayName("Throws EmptyMessageException when content is blank")
        void sendMessage_blankContent_throwsEmptyMessageException(String blank) {
            validRequest.setContent(blank);

            assertThatThrownBy(() -> messageService.sendMessage(validRequest))
                    .isInstanceOf(EmptyMessageException.class);

            verifyNoInteractions(userRepository, messageRepository, notificationService);
        }

        @Test
        @DisplayName("Throws MessageTooLongException when content exceeds 1000 chars after trim")
        void sendMessage_contentExceedsMaxLength_throwsMessageTooLongException() {
            validRequest.setContent("A".repeat(1001));

            assertThatThrownBy(() -> messageService.sendMessage(validRequest))
                    .isInstanceOf(MessageTooLongException.class);

            verifyNoInteractions(userRepository, messageRepository, notificationService);
        }

        @Test
        @DisplayName("Accepts message with exactly 1000 characters (boundary)")
        void sendMessage_contentExactlyMaxLength_doesNotThrow() {
            validRequest.setContent("A".repeat(1000));

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMaxMessageId()).thenReturn(null);

            Message saved = buildMessage(1000001, alice, bob, "A".repeat(1000));
            when(messageRepository.save(any(Message.class))).thenReturn(saved);

            assertThatCode(() -> messageService.sendMessage(validRequest))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Throws UserNotFoundException when sender ID does not exist")
        void sendMessage_senderNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> messageService.sendMessage(validRequest))
                    .isInstanceOf(UserNotFoundException.class);

            verify(messageRepository, never()).save(any());
            verifyNoInteractions(notificationService);
        }

        @Test
        @DisplayName("Throws UserNotFoundException when receiver ID does not exist")
        void sendMessage_receiverNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> messageService.sendMessage(validRequest))
                    .isInstanceOf(UserNotFoundException.class);

            verify(messageRepository, never()).save(any());
            verifyNoInteractions(notificationService);
        }

        @Test
        @DisplayName("Sets a non-null timestamp on the saved message")
        void sendMessage_success_setsTimestamp() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMaxMessageId()).thenReturn(null);

            Message saved = buildMessage(1000001, alice, bob, "Hello, Bob!");
            when(messageRepository.save(any(Message.class))).thenReturn(saved);

            messageService.sendMessage(validRequest);

            ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
            verify(messageRepository).save(captor.capture());
            assertThat(captor.getValue().getTimestamp()).isNotNull();
        }

        @Test
        @DisplayName("Does not send notification when save throws an exception")
        void sendMessage_saveFails_notificationNotSent() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMaxMessageId()).thenReturn(null);
            when(messageRepository.save(any(Message.class)))
                    .thenThrow(new RuntimeException("DB error"));

            assertThatThrownBy(() -> messageService.sendMessage(validRequest))
                    .isInstanceOf(RuntimeException.class);

            verifyNoInteractions(notificationService);
        }
    }

    @Nested
    @DisplayName("getConversation()")
    class GetConversationTests {

        @Test
        @DisplayName("Returns ordered list of messages between two valid users")
        void getConversation_validUsers_returnsList() {
            Message m1 = buildMessage(1000001, alice, bob, "Hi Bob");
            Message m2 = buildMessage(1000002, bob, alice, "Hi Alice");

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findConversation(alice, bob)).thenReturn(List.of(m1, m2));

            List<MessageDTO> result = messageService.getConversation(1, 2);

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getContent()).isEqualTo("Hi Bob");
            assertThat(result.get(0).isMine()).isTrue();
            assertThat(result.get(1).getContent()).isEqualTo("Hi Alice");
            assertThat(result.get(1).isMine()).isFalse();
        }

        @Test
        @DisplayName("Returns empty list when no messages exist between two users")
        void getConversation_noMessages_returnsEmptyList() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findConversation(alice, bob)).thenReturn(Collections.emptyList());

            List<MessageDTO> result = messageService.getConversation(1, 2);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Throws SelfMessageException when user1 equals user2")
        void getConversation_sameIds_throwsSelfMessageException() {
            assertThatThrownBy(() -> messageService.getConversation(1, 1))
                    .isInstanceOf(SelfMessageException.class);

            verifyNoInteractions(userRepository, messageRepository);
        }

        @Test
        @DisplayName("Throws UserNotFoundException when user1 does not exist")
        void getConversation_user1NotFound_throwsUserNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> messageService.getConversation(1, 2))
                    .isInstanceOf(UserNotFoundException.class);

            verify(messageRepository, never()).findConversation(any(), any());
        }

        @Test
        @DisplayName("Throws UserNotFoundException when user2 does not exist")
        void getConversation_user2NotFound_throwsUserNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> messageService.getConversation(1, 2))
                    .isInstanceOf(UserNotFoundException.class);

            verify(messageRepository, never()).findConversation(any(), any());
        }

        @Test
        @DisplayName("Sets isMine correctly based on user1ID perspective")
        void getConversation_isMineSetCorrectly() {
            Message fromAlice = buildMessage(1000001, alice, bob, "From Alice");
            Message fromBob = buildMessage(1000002, bob, alice, "From Bob");

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findConversation(alice, bob))
                    .thenReturn(List.of(fromAlice, fromBob));

            List<MessageDTO> result = messageService.getConversation(1, 2);

            assertThat(result.get(0).isMine()).isTrue();
            assertThat(result.get(1).isMine()).isFalse();
        }

        @Test
        @DisplayName("Passes correct User objects to repository")
        void getConversation_passesCorrectUsersToRepo() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findConversation(alice, bob)).thenReturn(Collections.emptyList());

            messageService.getConversation(1, 2);

            verify(messageRepository).findConversation(alice, bob);
        }
    }

    @Nested
    @DisplayName("getMessagesForUser()")
    class GetMessagesForUserTests {

        @Test
        @DisplayName("Returns list of received messages for a valid user")
        void getMessagesForUser_validUser_returnsList() {
            Message m1 = buildMessage(1000001, alice, bob, "Hey Bob");
            Message m2 = buildMessage(1000002, alice, bob, "You there?");

            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMessagesForUser(2)).thenReturn(List.of(m1, m2));

            List<MessageDTO> result = messageService.getMessagesForUser(2);

            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Returns empty list when user has no received messages")
        void getMessagesForUser_noMessages_returnsEmptyList() {
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMessagesForUser(2)).thenReturn(Collections.emptyList());

            List<MessageDTO> result = messageService.getMessagesForUser(2);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Throws UserNotFoundException when userId does not exist")
        void getMessagesForUser_userNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(99)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> messageService.getMessagesForUser(99))
                    .isInstanceOf(UserNotFoundException.class);

            verify(messageRepository, never()).findMessagesForUser(anyInt());
        }

        @Test
        @DisplayName("Sets isMine=false for messages where queried user is the receiver")
        void getMessagesForUser_receivedMessages_isMineIsFalse() {
            Message received = buildMessage(1000001, alice, bob, "Hello Bob");

            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMessagesForUser(2)).thenReturn(List.of(received));

            List<MessageDTO> result = messageService.getMessagesForUser(2);

            assertThat(result.get(0).isMine()).isFalse();
        }

        @Test
        @DisplayName("Maps all DTO fields correctly")
        void getMessagesForUser_correctDTOMapping() {
            Message m = buildMessage(1000001, alice, bob, "Hello Bob");

            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMessagesForUser(2)).thenReturn(List.of(m));

            List<MessageDTO> result = messageService.getMessagesForUser(2);

            MessageDTO dto = result.get(0);
            assertThat(dto.getMessageId()).isEqualTo(1000001);
            assertThat(dto.getSenderId()).isEqualTo(1);
            assertThat(dto.getSenderUsername()).isEqualTo("alice");
            assertThat(dto.getReceiverId()).isEqualTo(2);
            assertThat(dto.getReceiverUsername()).isEqualTo("bob");
            assertThat(dto.getContent()).isEqualTo("Hello Bob");
            assertThat(dto.getCreatedAt()).isNotNull();
        }

        @Test
        @DisplayName("Calls repository with correct userId")
        void getMessagesForUser_callsRepoWithCorrectId() {
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(messageRepository.findMessagesForUser(2)).thenReturn(Collections.emptyList());

            messageService.getMessagesForUser(2);

            verify(messageRepository, times(1)).findMessagesForUser(2);
        }
    }

    private Message buildMessage(Integer id, User sender, User receiver, String text) {
        Message m = new Message();
        m.setMessageID(id);
        m.setSender(sender);
        m.setReceiver(receiver);
        m.setMessageText(text);
        m.setTimestamp(Timestamp.from(Instant.now()));
        return m;
    }
}