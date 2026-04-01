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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
    private MessageRequestDTO request;

    @BeforeEach
    void setUp() {
        alice = new User();
        alice.setUserID(1);
        alice.setUsername("alice");

        bob = new User();
        bob.setUserID(2);
        bob.setUsername("bob");

        request = new MessageRequestDTO();
        request.setSenderId(1);
        request.setReceiverId(2);
        request.setContent("Hey!");
    }

    @Test
    void sendMessage_valid_returnsDTO() {
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(userRepository.findById(2)).thenReturn(Optional.of(bob));
        when(messageRepository.findMaxMessageId()).thenReturn(1000000);
        when(messageRepository.save(any())).thenReturn(buildMessage(1000001, alice, bob, "Hey!"));

        MessageDTO result = messageService.sendMessage(request);

        assertThat(result.getContent()).isEqualTo("Hey!");
        assertThat(result.getTimestamp()).isNotNull();
        verify(notificationService).createNotification(eq(2), contains("alice"));
    }

    @Test
    void sendMessage_selfMessage_throws() {
        request.setReceiverId(1);

        assertThatThrownBy(() -> messageService.sendMessage(request))
                .isInstanceOf(SelfMessageException.class);

        verifyNoInteractions(userRepository, messageRepository, notificationService);
    }

    @Test
    void sendMessage_emptyContent_throws() {
        request.setContent("   ");

        assertThatThrownBy(() -> messageService.sendMessage(request))
                .isInstanceOf(EmptyMessageException.class);
    }

    @Test
    void sendMessage_contentTooLong_throws() {
        request.setContent("A".repeat(1001));

        assertThatThrownBy(() -> messageService.sendMessage(request))
                .isInstanceOf(MessageTooLongException.class);
    }

    @Test
    void sendMessage_userNotFound_throws() {
        when(userRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> messageService.sendMessage(request))
                .isInstanceOf(UserNotFoundException.class);

        verify(messageRepository, never()).save(any());
    }

    @Test
    void getConversation_validUsers_returnsList() {
        Message m = buildMessage(1000001, alice, bob, "Hey!");
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(userRepository.findById(2)).thenReturn(Optional.of(bob));
        when(messageRepository.findConversation(alice, bob)).thenReturn(List.of(m));

        List<MessageDTO> result = messageService.getConversation(1, 2);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSenderId()).isEqualTo(1);
    }

    @Test
    void getConversation_sameUser_throws() {
        assertThatThrownBy(() -> messageService.getConversation(1, 1))
                .isInstanceOf(SelfMessageException.class);
    }

    @Test
    void getMessagesForUser_validUser_returnsList() {
        when(userRepository.findById(2)).thenReturn(Optional.of(bob));
        when(messageRepository.findMessagesForUser(2))
                .thenReturn(List.of(buildMessage(1000001, alice, bob, "Hey!")));

        List<MessageDTO> result = messageService.getMessagesForUser(2);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getReceiverId()).isEqualTo(2);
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
