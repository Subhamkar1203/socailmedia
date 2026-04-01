package com.socialmedia.controller;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.exception.*;
import com.socialmedia.service.FriendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FriendController.class)
class FriendControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private FriendService friendService;

        private FriendResponseDTO sampleDTO;

        @BeforeEach
        void setUp() {
                sampleDTO = new FriendResponseDTO();
                sampleDTO.setFriendshipID(1);
                sampleDTO.setUserID1(1);
                sampleDTO.setUsername1("alice");
                sampleDTO.setUserID2(2);
                sampleDTO.setUsername2("bob");
                sampleDTO.setStatus("pending");
        }

        @Test
        void sendRequest_success_returns200() throws Exception {
                when(friendService.sendRequest(1, 2)).thenReturn(sampleDTO);

                mockMvc.perform(post("/api/friends/request/1/2"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("pending"))
                                .andExpect(jsonPath("$.username1").value("alice"));
        }

        @Test
        void sendRequest_selfRequest_returns400() throws Exception {
                when(friendService.sendRequest(1, 1)).thenThrow(new SelfFriendRequestException());

                mockMvc.perform(post("/api/friends/request/1/1"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void acceptRequest_success_returns200() throws Exception {
                sampleDTO.setStatus("accepted");
                when(friendService.acceptRequest(1, 2)).thenReturn(sampleDTO);

                mockMvc.perform(post("/api/friends/accept/1/2"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("accepted"));
        }

        @Test
        void acceptRequest_unauthorized_returns400() throws Exception {
                when(friendService.acceptRequest(1, 99)).thenThrow(new UnauthorizedFriendActionException("accept"));

                mockMvc.perform(post("/api/friends/accept/1/99"))
                                .andExpect(status().isBadRequest());
        }

        @Test
        void rejectRequest_success_returns200() throws Exception {
                when(friendService.rejectRequest(1, 2)).thenReturn("Friend request rejected successfully.");

                mockMvc.perform(post("/api/friends/reject/1/2"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Friend request rejected successfully."));
        }

        @Test
        void unfriend_success_returns200() throws Exception {
                when(friendService.unfriend(1, 2)).thenReturn("Unfriended successfully.");

                mockMvc.perform(post("/api/friends/unfriend/1/2"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Unfriended successfully."));
        }

        @Test
        void getPendingRequests_validUser_returnsList() throws Exception {
                when(friendService.getPendingRequests(2)).thenReturn(List.of(sampleDTO));

                mockMvc.perform(get("/api/friends/requests/2"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1));
        }
}