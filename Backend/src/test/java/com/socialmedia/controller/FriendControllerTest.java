package com.socialmedia.controller;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.exception.SelfFriendRequestException;
import com.socialmedia.service.FriendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FriendControllerTest {

        @Mock
        private FriendService friendService;

        private FriendController friendController;
        private FriendResponseDTO sampleDTO;

        @BeforeEach
        void setUp() {
                friendController = new FriendController();
                ReflectionTestUtils.setField(friendController, "friendService", friendService);
                sampleDTO = new FriendResponseDTO(1, 1, "alice", 2, "bob", "pending");
        }

        @SuppressWarnings("unchecked")
        private <T> T body(ResponseEntity<?> response) {
                return (T) response.getBody();
        }

        private void assertOk(ResponseEntity<?> response) {
                assertTrue(response.getStatusCode().is2xxSuccessful());
        }

        @Test
        void getFriends_returnsNonEmptyList() {
                when(friendService.getFriends(1)).thenReturn(List.of(sampleDTO));

                ResponseEntity<?> response = friendController.getFriends(1);
                List<FriendResponseDTO> result = body(response);

                assertOk(response);
                assertFalse(result.isEmpty());
                assertTrue(result.get(0).getUsername1().equals("alice"));
        }

        @Test
        void getFriends_noFriends_returnsEmptyList() {
                when(friendService.getFriends(3)).thenReturn(List.of());

                ResponseEntity<?> response = friendController.getFriends(3);
                List<FriendResponseDTO> result = body(response);

                assertOk(response);
                assertTrue(result.isEmpty());
        }

        @Test
        void sendRequest_returnsPendingResponse() {
                when(friendService.sendRequest(1, 2)).thenReturn(sampleDTO);

                ResponseEntity<?> response = friendController.sendRequest(1, 2);
                FriendResponseDTO result = body(response);

                assertOk(response);
                assertTrue(result.getStatus().equals("pending"));
                assertFalse(result.getUsername2().isEmpty());
        }

        @Test
        void sendRequest_selfRequest_returnsBadRequest() {
                when(friendService.sendRequest(1, 1)).thenThrow(new SelfFriendRequestException());

                ResponseEntity<?> response = friendController.sendRequest(1, 1);

                assertTrue(response.getStatusCode().is4xxClientError());
                assertFalse(String.valueOf(response.getBody()).isEmpty());
        }

        @Test
        void acceptRequest_returnsAcceptedResponse() {
                FriendResponseDTO accepted = new FriendResponseDTO(1, 1, "alice", 2, "bob", "accepted");
                when(friendService.acceptRequest(1, 2)).thenReturn(accepted);

                ResponseEntity<?> response = friendController.acceptRequest(1, 2);
                FriendResponseDTO result = body(response);

                assertOk(response);
                assertTrue(result.getStatus().equals("accepted"));
        }

        @Test
        void rejectRequest_returnsSuccessMessage() {
                when(friendService.rejectRequest(1, 2)).thenReturn("Friend request rejected successfully.");

                ResponseEntity<?> response = friendController.rejectRequest(1, 2);

                assertOk(response);
                assertTrue(String.valueOf(response.getBody()).contains("rejected"));
        }

        @Test
        void unfriend_returnsSuccessMessage() {
                when(friendService.unfriend(1, 2)).thenReturn("Unfriended successfully.");

                ResponseEntity<?> response = friendController.unfriend(1, 2);

                assertOk(response);
                assertTrue(String.valueOf(response.getBody()).contains("Unfriended"));
        }

        @Test
        void getPendingRequests_returnsEmptyList() {
                when(friendService.getPendingRequests(2)).thenReturn(List.of());

                ResponseEntity<?> response = friendController.getPendingRequests(2);
                List<FriendResponseDTO> result = body(response);

                assertOk(response);
                assertTrue(result.isEmpty());
        }

        @Test
        void getSentRequests_returnsNonEmptyList() {
                when(friendService.getSentRequests(1)).thenReturn(List.of(sampleDTO));

                ResponseEntity<?> response = friendController.getSentRequests(1);
                List<FriendResponseDTO> result = body(response);

                assertOk(response);
                assertFalse(result.isEmpty());
        }

        @Test
        void getFriendStatus_returnsExpectedMap() {
                Map<String, Object> status = new HashMap<>();
                status.put("areFriends", true);
                status.put("status", "accepted");
                when(friendService.getFriendStatus(1, 2)).thenReturn(status);

                ResponseEntity<?> response = friendController.getFriendStatus(1, 2);
                Map<?, ?> result = body(response);

                assertOk(response);
                assertTrue(Boolean.TRUE.equals(result.get("areFriends")));
                assertFalse(String.valueOf(result.get("status")).isEmpty());
        }

        @Test
        void getFriendIds_returnsNonEmptyList() {
                when(friendService.getFriendIds(1)).thenReturn(List.of(2, 3));

                ResponseEntity<?> response = friendController.getFriendIds(1);
                List<Integer> result = body(response);

                assertOk(response);
                assertFalse(result.isEmpty());
                assertTrue(result.contains(2));
        }

        @Test
        void findFriendByName_returnsMatchingFriend() {
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("found", true);
                resultMap.put("username", "alice");
                when(friendService.findFriendByName("alice", 1)).thenReturn(resultMap);

                ResponseEntity<?> response = friendController.findFriendByName("alice", 1);
                Map<?, ?> result = body(response);

                assertOk(response);
                assertTrue(Boolean.TRUE.equals(result.get("found")));
                assertFalse(String.valueOf(result.get("username")).isEmpty());
        }

        @Test
        void findFriendByEmail_returnsMatchingFriend() {
                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("found", true);
                resultMap.put("email", "alice@example.com");
                when(friendService.findFriendByEmail("alice@example.com", 1)).thenReturn(resultMap);

                ResponseEntity<?> response = friendController.findFriendByEmail("alice@example.com", 1);
                Map<?, ?> result = body(response);

                assertOk(response);
                assertTrue(Boolean.TRUE.equals(result.get("found")));
                assertFalse(String.valueOf(result.get("email")).isEmpty());
        }
}
