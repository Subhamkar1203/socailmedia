package com.socialmedia.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.socialmedia.dto.MessageDTO;
import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.exception.*;
import com.socialmedia.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MessageController.class)
class MessageControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private MessageService messageService;

        @Autowired
        private ObjectMapper objectMapper;

        private MessageDTO sampleDTO;
        private MessageRequestDTO sampleRequest;

        @BeforeEach
        void setUp() {
                sampleDTO = MessageDTO.builder()
                                .messageId(1000001)
                                .senderId(1).senderUsername("alice")
                                .receiverId(2).receiverUsername("bob")
                                .content("Hello!")
                                .createdAt(LocalDateTime.now())
                                .isMine(true)
                                .build();

                sampleRequest = new MessageRequestDTO();
                sampleRequest.setSenderId(1);
                sampleRequest.setReceiverId(2);
                sampleRequest.setContent("Hello!");
        }

        @Test
        void sendMessage_success_returns200() throws Exception {
                when(messageService.sendMessage(any())).thenReturn(sampleDTO);

                mockMvc.perform(post("/api/messages")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(sampleRequest)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.senderId").value(1))
                                .andExpect(jsonPath("$.content").value("Hello!"));
        }

        @Test
        void sendMessage_selfMessage_returns400() throws Exception {
                when(messageService.sendMessage(any())).thenThrow(new SelfMessageException());

                sampleRequest.setReceiverId(1);
                mockMvc.perform(post("/api/messages")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(sampleRequest)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void sendMessage_userNotFound_returns404() throws Exception {
                when(messageService.sendMessage(any())).thenThrow(new UserNotFoundException(99));

                mockMvc.perform(post("/api/messages")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(sampleRequest)))
                                .andExpect(status().isNotFound());
        }

        @Test
        void getMessages_validUser_returnsList() throws Exception {
                when(messageService.getMessagesForUser(1)).thenReturn(List.of(sampleDTO));

                mockMvc.perform(get("/api/messages/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].content").value("Hello!"));
        }

        @Test
        void getMessages_noMessages_returnsEmptyList() throws Exception {
                when(messageService.getMessagesForUser(1)).thenReturn(Collections.emptyList());

                mockMvc.perform(get("/api/messages/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void getConversation_validUsers_returnsList() throws Exception {
                when(messageService.getConversation(1, 2)).thenReturn(List.of(sampleDTO));

                mockMvc.perform(get("/api/messages/chat").param("user1", "1").param("user2", "2"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1));
        }

        @Test
        void getConversation_sameUser_returns400() throws Exception {
                when(messageService.getConversation(1, 1)).thenThrow(new SelfMessageException());

                mockMvc.perform(get("/api/messages/chat").param("user1", "1").param("user2", "1"))
                                .andExpect(status().isBadRequest());
        }
}