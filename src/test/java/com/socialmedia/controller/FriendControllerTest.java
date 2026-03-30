package com.socialmedia.controller;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.exception.*;
import com.socialmedia.service.FriendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FriendController.class)
@DisplayName("FriendController Tests")
class FriendControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private FriendService friendService;

        private FriendResponseDTO pendingDTO;
        private FriendResponseDTO acceptedDTO;

        @BeforeEach
        void setUp() {
                pendingDTO = new FriendResponseDTO();
                pendingDTO.setFriendshipID(1);
                pendingDTO.setUserID1(1);
                pendingDTO.setUsername1("alice");
                pendingDTO.setUserID2(2);
                pendingDTO.setUsername2("bob");
                pendingDTO.setStatus("pending");

                acceptedDTO = new FriendResponseDTO();
                acceptedDTO.setFriendshipID(1);
                acceptedDTO.setUserID1(1);
                acceptedDTO.setUsername1("alice");
                acceptedDTO.setUserID2(2);
                acceptedDTO.setUsername2("bob");
                acceptedDTO.setStatus("accepted");
        }

        @Nested
        @DisplayName("GET /api/friends/{userID} — getFriends")
        class GetFriendsTests {

                @Test
                @DisplayName("Returns 200 and list of accepted friends for a valid user")
                void getFriends_validUser_returns200AndList() throws Exception {
                        when(friendService.getFriends(1)).thenReturn(List.of(acceptedDTO));

                        mockMvc.perform(get("/api/friends/1"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.length()").value(1))
                                        .andExpect(jsonPath("$[0].friendshipID").value(1))
                                        .andExpect(jsonPath("$[0].userID1").value(1))
                                        .andExpect(jsonPath("$[0].username1").value("alice"))
                                        .andExpect(jsonPath("$[0].userID2").value(2))
                                        .andExpect(jsonPath("$[0].username2").value("bob"))
                                        .andExpect(jsonPath("$[0].status").value("accepted"));

                        verify(friendService, times(1)).getFriends(1);
                }

                @Test
                @DisplayName("Returns 200 and empty list when user has no friends")
                void getFriends_noFriends_returns200EmptyList() throws Exception {
                        when(friendService.getFriends(1)).thenReturn(Collections.emptyList());

                        mockMvc.perform(get("/api/friends/1"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.length()").value(0));
                }

                @Test
                @DisplayName("Returns 400 when user does not exist")
                void getFriends_userNotFound_returns400() throws Exception {
                        when(friendService.getFriends(99))
                                        .thenThrow(new UserNotFoundException(99));

                        mockMvc.perform(get("/api/friends/99"))
                                        .andExpect(status().isBadRequest());
                }
        }

        @Nested
        @DisplayName("POST /api/friends/request/{senderID}/{receiverID} — sendRequest")
        class SendRequestTests {

                @Test
                @DisplayName("Returns 200 and pending DTO on successful friend request")
                void sendRequest_valid_returns200AndDTO() throws Exception {
                        when(friendService.sendRequest(1, 2)).thenReturn(pendingDTO);

                        mockMvc.perform(post("/api/friends/request/1/2"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.friendshipID").value(1))
                                        .andExpect(jsonPath("$.status").value("pending"));

                        verify(friendService, times(1)).sendRequest(1, 2);
                }

                @Test
                @DisplayName("Returns 400 when sender and receiver are the same")
                void sendRequest_selfRequest_returns400() throws Exception {
                        when(friendService.sendRequest(1, 1))
                                        .thenThrow(new SelfFriendRequestException());

                        mockMvc.perform(post("/api/friends/request/1/1"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when sender does not exist")
                void sendRequest_senderNotFound_returns400() throws Exception {
                        when(friendService.sendRequest(99, 2))
                                        .thenThrow(new UserNotFoundException(99));

                        mockMvc.perform(post("/api/friends/request/99/2"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when receiver does not exist")
                void sendRequest_receiverNotFound_returns400() throws Exception {
                        when(friendService.sendRequest(1, 99))
                                        .thenThrow(new UserNotFoundException(99));

                        mockMvc.perform(post("/api/friends/request/1/99"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when users are already friends")
                void sendRequest_alreadyFriends_returns400() throws Exception {
                        when(friendService.sendRequest(1, 2))
                                        .thenThrow(new AlreadyFriendsException());

                        mockMvc.perform(post("/api/friends/request/1/2"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when friend request already exists")
                void sendRequest_requestAlreadyExists_returns400() throws Exception {
                        when(friendService.sendRequest(1, 2))
                                        .thenThrow(new FriendRequestAlreadyExistsException());

                        mockMvc.perform(post("/api/friends/request/1/2"))
                                        .andExpect(status().isBadRequest());
                }
        }

        @Nested
        @DisplayName("POST /api/friends/accept/{friendRequestId}/{currentUserID} — acceptRequest")
        class AcceptRequestTests {

                @Test
                @DisplayName("Returns 200 and accepted DTO on successful accept")
                void acceptRequest_valid_returns200AndDTO() throws Exception {
                        when(friendService.acceptRequest(1, 2)).thenReturn(acceptedDTO);

                        mockMvc.perform(post("/api/friends/accept/1/2"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.friendshipID").value(1))
                                        .andExpect(jsonPath("$.status").value("accepted"));

                        verify(friendService, times(1)).acceptRequest(1, 2);
                }

                @Test
                @DisplayName("Returns 400 when friendship request does not exist")
                void acceptRequest_requestNotFound_returns400() throws Exception {
                        when(friendService.acceptRequest(999, 2))
                                        .thenThrow(new FriendRequestNotFoundException(999));

                        mockMvc.perform(post("/api/friends/accept/999/2"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when current user is not the receiver of the request")
                void acceptRequest_unauthorizedUser_returns400() throws Exception {
                        when(friendService.acceptRequest(1, 99))
                                        .thenThrow(new UnauthorizedFriendActionException("accept"));

                        mockMvc.perform(post("/api/friends/accept/1/99"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when friendship is not in pending state")
                void acceptRequest_notPending_returns400() throws Exception {
                        when(friendService.acceptRequest(1, 2))
                                        .thenThrow(new FriendRequestNotPendingException());

                        mockMvc.perform(post("/api/friends/accept/1/2"))
                                        .andExpect(status().isBadRequest());
                }
        }

        @Nested
        @DisplayName("POST /api/friends/reject/{friendRequestId}/{currentUserID} — rejectRequest")
        class RejectRequestTests {

                @Test
                @DisplayName("Returns 200 and success message on successful reject")
                void rejectRequest_valid_returns200AndMessage() throws Exception {
                        when(friendService.rejectRequest(1, 2))
                                        .thenReturn("Friend request rejected successfully.");

                        mockMvc.perform(post("/api/friends/reject/1/2"))
                                        .andExpect(status().isOk())
                                        .andExpect(content().string("Friend request rejected successfully."));

                        verify(friendService, times(1)).rejectRequest(1, 2);
                }

                @Test
                @DisplayName("Returns 400 when friendship request does not exist")
                void rejectRequest_requestNotFound_returns400() throws Exception {
                        when(friendService.rejectRequest(999, 2))
                                        .thenThrow(new FriendRequestNotFoundException(999));

                        mockMvc.perform(post("/api/friends/reject/999/2"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when current user is not the receiver of the request")
                void rejectRequest_unauthorizedUser_returns400() throws Exception {
                        when(friendService.rejectRequest(1, 99))
                                        .thenThrow(new UnauthorizedFriendActionException("reject"));

                        mockMvc.perform(post("/api/friends/reject/1/99"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when friendship is not in pending state")
                void rejectRequest_notPending_returns400() throws Exception {
                        when(friendService.rejectRequest(1, 2))
                                        .thenThrow(new FriendRequestNotPendingException());

                        mockMvc.perform(post("/api/friends/reject/1/2"))
                                        .andExpect(status().isBadRequest());
                }
        }

        @Nested
        @DisplayName("POST /api/friends/unfriend/{currentUserID}/{targetUserID} — unfriend")
        class UnfriendTests {

                @Test
                @DisplayName("Returns 200 and success message on successful unfriend")
                void unfriend_valid_returns200AndMessage() throws Exception {
                        when(friendService.unfriend(1, 2))
                                        .thenReturn("Unfriended successfully.");

                        mockMvc.perform(post("/api/friends/unfriend/1/2"))
                                        .andExpect(status().isOk())
                                        .andExpect(content().string("Unfriended successfully."));

                        verify(friendService, times(1)).unfriend(1, 2);
                }

                @Test
                @DisplayName("Returns 400 when currentUserID equals targetUserID")
                void unfriend_selfUnfriend_returns400() throws Exception {
                        when(friendService.unfriend(1, 1))
                                        .thenThrow(new SelfFriendRequestException());

                        mockMvc.perform(post("/api/friends/unfriend/1/1"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when current user does not exist")
                void unfriend_currentUserNotFound_returns400() throws Exception {
                        when(friendService.unfriend(99, 2))
                                        .thenThrow(new UserNotFoundException(99));

                        mockMvc.perform(post("/api/friends/unfriend/99/2"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when target user does not exist")
                void unfriend_targetUserNotFound_returns400() throws Exception {
                        when(friendService.unfriend(1, 99))
                                        .thenThrow(new UserNotFoundException(99));

                        mockMvc.perform(post("/api/friends/unfriend/1/99"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when no friendship exists between the users")
                void unfriend_friendshipNotFound_returns400() throws Exception {
                        when(friendService.unfriend(1, 2))
                                        .thenThrow(new FriendshipNotFoundException());

                        mockMvc.perform(post("/api/friends/unfriend/1/2"))
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("Returns 400 when friendship exists but is not accepted")
                void unfriend_notFriends_returns400() throws Exception {
                        when(friendService.unfriend(1, 2))
                                        .thenThrow(new NotFriendsException());

                        mockMvc.perform(post("/api/friends/unfriend/1/2"))
                                        .andExpect(status().isBadRequest());
                }
        }

        @Nested
        @DisplayName("GET /api/friends/requests/{userID} — getPendingRequests")
        class GetPendingRequestsTests {

                @Test
                @DisplayName("Returns 200 and list of pending requests for a valid user")
                void getPendingRequests_validUser_returns200AndList() throws Exception {
                        when(friendService.getPendingRequests(2)).thenReturn(List.of(pendingDTO));

                        mockMvc.perform(get("/api/friends/requests/2"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.length()").value(1))
                                        .andExpect(jsonPath("$[0].status").value("pending"))
                                        .andExpect(jsonPath("$[0].userID2").value(2));

                        verify(friendService, times(1)).getPendingRequests(2);
                }

                @Test
                @DisplayName("Returns 200 and empty list when user has no pending requests")
                void getPendingRequests_noPending_returns200EmptyList() throws Exception {
                        when(friendService.getPendingRequests(2)).thenReturn(Collections.emptyList());

                        mockMvc.perform(get("/api/friends/requests/2"))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.length()").value(0));
                }

                @Test
                @DisplayName("Returns 400 when user does not exist")
                void getPendingRequests_userNotFound_returns400() throws Exception {
                        when(friendService.getPendingRequests(99))
                                        .thenThrow(new UserNotFoundException(99));

                        mockMvc.perform(get("/api/friends/requests/99"))
                                        .andExpect(status().isBadRequest());
                }
        }
}