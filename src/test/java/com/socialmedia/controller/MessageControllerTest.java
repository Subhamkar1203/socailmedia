package com.socialmedia.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.socialmedia.dto.MessageDTO;
import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.exception.EmptyMessageException;
import com.socialmedia.exception.MessageTooLongException;
import com.socialmedia.exception.SelfMessageException;
import com.socialmedia.exception.UserNotFoundException;
import com.socialmedia.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MessageController.class)
@DisplayName("MessageController Tests")
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MessageService messageService;

    @Autowired
    private ObjectMapper objectMapper;

    private MessageDTO sampleMessageDTO;
    private MessageRequestDTO sampleRequest;

    @BeforeEach
    void setUp() {
        sampleMessageDTO = MessageDTO.builder()
                .messageId(1000001)
                .senderId(1)
                .senderUsername("alice")
                .receiverId(2)
                .receiverUsername("bob")
                .content("Hello, Bob!")
                .createdAt(LocalDateTime.of(2024, 1, 15, 10, 30, 0))
                .isMine(true)
                .build();

        sampleRequest = new MessageRequestDTO();
        sampleRequest.setSenderId(1);
        sampleRequest.setReceiverId(2);
        sampleRequest.setContent("Hello, Bob!");
    }

    // ─────────────────────────────────────────────────────────────
    // POST /api/messages
    // ─────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("POST /api/messages — sendMessage")
    class SendMessageTests {

        @Test
        @DisplayName("Returns 200 and MessageDTO on successful send")
        void sendMessage_success_returns200AndDTO() throws Exception {
            when(messageService.sendMessage(any(MessageRequestDTO.class)))
                    .thenReturn(sampleMessageDTO);

            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.messageId").value(1000001))
                    .andExpect(jsonPath("$.senderId").value(1))
                    .andExpect(jsonPath("$.senderUsername").value("alice"))
                    .andExpect(jsonPath("$.receiverId").value(2))
                    .andExpect(jsonPath("$.receiverUsername").value("bob"))
                    .andExpect(jsonPath("$.content").value("Hello, Bob!"))
                    .andExpect(jsonPath("$.mine").value(true));

            verify(messageService, times(1)).sendMessage(any(MessageRequestDTO.class));
        }

        @Test
        @DisplayName("Returns 400 when sender and receiver are the same (SelfMessageException)")
        void sendMessage_selfMessage_returns400() throws Exception {
            when(messageService.sendMessage(any(MessageRequestDTO.class)))
                    .thenThrow(new SelfMessageException());

            sampleRequest.setReceiverId(1); // same as senderId

            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Returns 400 when message content is empty (EmptyMessageException)")
        void sendMessage_emptyContent_returns400() throws Exception {
            when(messageService.sendMessage(any(MessageRequestDTO.class)))
                    .thenThrow(new EmptyMessageException());

            sampleRequest.setContent("");

            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Returns 400 when message exceeds max length (MessageTooLongException)")
        void sendMessage_contentTooLong_returns400() throws Exception {
            when(messageService.sendMessage(any(MessageRequestDTO.class)))
                    .thenThrow(new MessageTooLongException(1000));

            sampleRequest.setContent("A".repeat(1001));

            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Returns 404 when sender does not exist (UserNotFoundException)")
        void sendMessage_senderNotFound_returns404() throws Exception {
            when(messageService.sendMessage(any(MessageRequestDTO.class)))
                    .thenThrow(new UserNotFoundException(99));

            sampleRequest.setSenderId(99);

            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Returns 404 when receiver does not exist (UserNotFoundException)")
        void sendMessage_receiverNotFound_returns404() throws Exception {
            when(messageService.sendMessage(any(MessageRequestDTO.class)))
                    .thenThrow(new UserNotFoundException(99));

            sampleRequest.setReceiverId(99);

            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(sampleRequest)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Returns 500 when request body is missing (handled by global handler)")
        void sendMessage_missingBody_returns500() throws Exception {
            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("Returns 500 when Content-Type is not JSON (handled by global handler)")
        void sendMessage_wrongContentType_returns500() throws Exception {
            mockMvc.perform(post("/api/messages")
                    .contentType(MediaType.TEXT_PLAIN)
                    .content("some text"))
                    .andExpect(status().isInternalServerError());
        }
    }

    // ─────────────────────────────────────────────────────────────
    // GET /api/messages/{userId}
    // ─────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("GET /api/messages/{userId} — getMessages")
    class GetMessagesForUserTests {

        @Test
        @DisplayName("Returns 200 and list of messages for a valid user")
        void getMessages_validUser_returns200AndList() throws Exception {
            when(messageService.getMessagesForUser(1))
                    .thenReturn(List.of(sampleMessageDTO));

            mockMvc.perform(get("/api/messages/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].messageId").value(1000001))
                    .andExpect(jsonPath("$[0].senderId").value(1))
                    .andExpect(jsonPath("$[0].content").value("Hello, Bob!"));

            verify(messageService, times(1)).getMessagesForUser(1);
        }

        @Test
        @DisplayName("Returns 200 and empty list when user has no messages")
        void getMessages_noMessages_returns200EmptyList() throws Exception {
            when(messageService.getMessagesForUser(1))
                    .thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/messages/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("Returns 404 when user does not exist")
        void getMessages_userNotFound_returns404() throws Exception {
            when(messageService.getMessagesForUser(99))
                    .thenThrow(new UserNotFoundException(99));

            mockMvc.perform(get("/api/messages/99"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Returns 500 when userId path variable is not a number (handled by global handler)")
        void getMessages_invalidPathVariable_returns500() throws Exception {
            mockMvc.perform(get("/api/messages/abc"))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("Returns 200 and multiple messages for a user with many messages")
        void getMessages_multipleMessages_returnsAll() throws Exception {
            MessageDTO msg2 = MessageDTO.builder()
                    .messageId(1000002)
                    .senderId(3)
                    .senderUsername("charlie")
                    .receiverId(1)
                    .receiverUsername("alice")
                    .content("Hey Alice!")
                    .createdAt(LocalDateTime.now())
                    .isMine(false)
                    .build();

            when(messageService.getMessagesForUser(1))
                    .thenReturn(List.of(sampleMessageDTO, msg2));

            mockMvc.perform(get("/api/messages/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));
        }
    }

    // ─────────────────────────────────────────────────────────────
    // GET /api/messages/chat?user1=&user2=
    // ─────────────────────────────────────────────────────────────
    @Nested
    @DisplayName("GET /api/messages/chat — getConversation")
    class GetConversationTests {

        @Test
        @DisplayName("Returns 200 and conversation for two valid users")
        void getConversation_validUsers_returns200AndList() throws Exception {
            when(messageService.getConversation(1, 2))
                    .thenReturn(List.of(sampleMessageDTO));

            mockMvc.perform(get("/api/messages/chat")
                    .param("user1", "1")
                    .param("user2", "2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].senderId").value(1))
                    .andExpect(jsonPath("$[0].receiverId").value(2));

            verify(messageService, times(1)).getConversation(1, 2);
        }

        @Test
        @DisplayName("Returns 200 and empty list when no messages between users")
        void getConversation_noMessages_returns200EmptyList() throws Exception {
            when(messageService.getConversation(1, 2))
                    .thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/messages/chat")
                    .param("user1", "1")
                    .param("user2", "2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("Returns 400 when user1 equals user2 (SelfMessageException)")
        void getConversation_sameUser_returns400() throws Exception {
            when(messageService.getConversation(1, 1))
                    .thenThrow(new SelfMessageException());

            mockMvc.perform(get("/api/messages/chat")
                    .param("user1", "1")
                    .param("user2", "1"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Returns 404 when user1 does not exist")
        void getConversation_user1NotFound_returns404() throws Exception {
            when(messageService.getConversation(99, 2))
                    .thenThrow(new UserNotFoundException(99));

            mockMvc.perform(get("/api/messages/chat")
                    .param("user1", "99")
                    .param("user2", "2"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Returns 404 when user2 does not exist")
        void getConversation_user2NotFound_returns404() throws Exception {
            when(messageService.getConversation(1, 99))
                    .thenThrow(new UserNotFoundException(99));

            mockMvc.perform(get("/api/messages/chat")
                    .param("user1", "1")
                    .param("user2", "99"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Returns 500 when user1 param is missing (handled by global handler)")
        void getConversation_missingUser1Param_returns500() throws Exception {
            mockMvc.perform(get("/api/messages/chat")
                    .param("user2", "2"))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("Returns 500 when user2 param is missing (handled by global handler)")
        void getConversation_missingUser2Param_returns500() throws Exception {
            mockMvc.perform(get("/api/messages/chat")
                    .param("user1", "1"))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("Returns 500 when user params are non-numeric (handled by global handler)")
        void getConversation_nonNumericParams_returns500() throws Exception {
            mockMvc.perform(get("/api/messages/chat")
                    .param("user1", "abc")
                    .param("user2", "xyz"))
                    .andExpect(status().isInternalServerError());
        }
    }
}