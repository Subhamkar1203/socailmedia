package com.socialmedia.controller;

import com.socialmedia.dto.MessageDTO;
import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageControllerTest {

        @Mock
        private MessageService messageService;

        private MessageController messageController;
        private MessageDTO sampleDTO;
        private MessageRequestDTO sampleRequest;

        @BeforeEach
        void setUp() {
                messageController = new MessageController(messageService);

                sampleDTO = MessageDTO.builder()
                                .messageId(1000001)
                                .senderId(1)
                                .senderUsername("alice")
                                .receiverId(2)
                                .receiverUsername("bob")
                                .content("Hello!")
                                .timestamp(LocalDateTime.now())
                                .build();

                sampleRequest = new MessageRequestDTO();
                sampleRequest.setSenderId(1);
                sampleRequest.setReceiverId(2);
                sampleRequest.setContent("Hello!");
        }

        @Test
        void sendMessage_returnsMessage() {
                when(messageService.sendMessage(any())).thenReturn(sampleDTO);

                MessageDTO result = messageController.sendMessage(sampleRequest);

                assertFalse(result.getContent().isEmpty());
                assertTrue(result.getReceiverId().equals(2));
                assertTrue(result.getTimestamp() != null);
        }

        @Test
        void getMessages_returnsNonEmptyList() {
                when(messageService.getMessagesForUser(1)).thenReturn(List.of(sampleDTO));

                List<MessageDTO> result = messageController.getMessages(1);

                assertFalse(result.isEmpty());
                assertTrue(result.get(0).getContent().equals("Hello!"));
        }

        @Test
        void getConversation_returnsEmptyList() {
                when(messageService.getConversation(1, 2)).thenReturn(List.of());

                List<MessageDTO> result = messageController.getConversation(1, 2);

                assertTrue(result.isEmpty());
        }

        @Test
        void getSentMessages_returnsNonEmptyList() {
                when(messageService.getSentMessages(1)).thenReturn(List.of(sampleDTO));

                List<MessageDTO> result = messageController.getSentMessages(1);

                assertFalse(result.isEmpty());
                assertTrue(result.get(0).getSenderId().equals(1));
        }

        @Test
        void getReceivedMessages_returnsNonEmptyList() {
                when(messageService.getReceivedMessages(2)).thenReturn(List.of(sampleDTO));

                List<MessageDTO> result = messageController.getReceivedMessages(2);

                assertFalse(result.isEmpty());
                assertTrue(result.get(0).getReceiverId().equals(2));
        }

        @Test
        void getLatestMessages_returnsNonEmptyList() {
                when(messageService.getLatestMessages(1)).thenReturn(List.of(sampleDTO));

                List<MessageDTO> result = messageController.getLatestMessages(1);

                assertFalse(result.isEmpty());
                assertTrue(result.get(0).getMessageId().equals(1000001));
        }
}
