package com.socialmedia.service;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.entity.Friends;
import com.socialmedia.entity.User;
import com.socialmedia.exception.*;
import com.socialmedia.repository.FriendsRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.impl.FriendServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FriendService Tests")
class FriendServiceTest {

    @Mock
    private FriendsRepository friendsRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FriendServiceImpl friendService;

    private User alice;
    private User bob;
    private User charlie;

    @BeforeEach
    void setUp() {
        alice = new User();
        alice.setUserID(1);
        alice.setUsername("alice");

        bob = new User();
        bob.setUserID(2);
        bob.setUsername("bob");

        charlie = new User();
        charlie.setUserID(3);
        charlie.setUsername("charlie");
    }

    @Nested
    @DisplayName("sendRequest()")
    class SendRequestTests {

        @Test
        @DisplayName("Successfully sends a friend request and returns pending DTO")
        void sendRequest_valid_returnsPendingDTO() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.empty());
            when(friendsRepository.getMaxId()).thenReturn(0);

            Friends saved = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
            when(friendsRepository.save(any(Friends.class))).thenReturn(saved);

            FriendResponseDTO result = friendService.sendRequest(1, 2);

            assertThat(result).isNotNull();
            assertThat(result.getFriendshipID()).isEqualTo(1);
            assertThat(result.getUserID1()).isEqualTo(1);
            assertThat(result.getUsername1()).isEqualTo("alice");
            assertThat(result.getUserID2()).isEqualTo(2);
            assertThat(result.getUsername2()).isEqualTo("bob");
            assertThat(result.getStatus()).isEqualTo("pending");
        }

        @Test
        @DisplayName("Saves friendship with correct sender, receiver and pending status")
        void sendRequest_savesCorrectFields() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.empty());
            when(friendsRepository.getMaxId()).thenReturn(5);

            Friends saved = buildFriendship(6, alice, bob, Friends.FriendStatus.pending);
            when(friendsRepository.save(any(Friends.class))).thenReturn(saved);

            friendService.sendRequest(1, 2);

            ArgumentCaptor<Friends> captor = ArgumentCaptor.forClass(Friends.class);
            verify(friendsRepository).save(captor.capture());
            Friends captured = captor.getValue();

            assertThat(captured.getFriendshipID()).isEqualTo(6);
            assertThat(captured.getUserID1()).isEqualTo(alice);
            assertThat(captured.getUserID2()).isEqualTo(bob);
            assertThat(captured.getStatus()).isEqualTo(Friends.FriendStatus.pending);
        }

        @Test
        @DisplayName("Assigns friendshipID = maxId + 1")
        void sendRequest_incrementsId() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.empty());
            when(friendsRepository.getMaxId()).thenReturn(10);

            Friends saved = buildFriendship(11, alice, bob, Friends.FriendStatus.pending);
            when(friendsRepository.save(any(Friends.class))).thenReturn(saved);

            friendService.sendRequest(1, 2);

            ArgumentCaptor<Friends> captor = ArgumentCaptor.forClass(Friends.class);
            verify(friendsRepository).save(captor.capture());
            assertThat(captor.getValue().getFriendshipID()).isEqualTo(11);
        }

        @Test
        @DisplayName("Throws SelfFriendRequestException when sender equals receiver")
        void sendRequest_selfRequest_throwsSelfFriendRequestException() {
            assertThatThrownBy(() -> friendService.sendRequest(1, 1))
                    .isInstanceOf(SelfFriendRequestException.class);

            verifyNoInteractions(userRepository, friendsRepository);
        }

        @Test
        @DisplayName("Throws UserNotFoundException when sender does not exist")
        void sendRequest_senderNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.sendRequest(1, 2))
                    .isInstanceOf(UserNotFoundException.class);

            verify(friendsRepository, never()).save(any());
        }

        @Test
        @DisplayName("Throws UserNotFoundException when receiver does not exist")
        void sendRequest_receiverNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.sendRequest(1, 2))
                    .isInstanceOf(UserNotFoundException.class);

            verify(friendsRepository, never()).save(any());
        }

        @Test
        @DisplayName("Throws AlreadyFriendsException when friendship is already accepted")
        void sendRequest_alreadyFriends_throwsAlreadyFriendsException() {
            Friends existing = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.of(existing));

            assertThatThrownBy(() -> friendService.sendRequest(1, 2))
                    .isInstanceOf(AlreadyFriendsException.class);

            verify(friendsRepository, never()).save(any());
        }

        @Test
        @DisplayName("Throws FriendRequestAlreadyExistsException when request is still pending")
        void sendRequest_pendingExists_throwsFriendRequestAlreadyExistsException() {
            Friends existing = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.of(existing));

            assertThatThrownBy(() -> friendService.sendRequest(1, 2))
                    .isInstanceOf(FriendRequestAlreadyExistsException.class);

            verify(friendsRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("acceptRequest()")
    class AcceptRequestTests {

        @Test
        @DisplayName("Successfully accepts a pending request and returns accepted DTO")
        void acceptRequest_valid_returnsAcceptedDTO() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);

            when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

            Friends accepted = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
            when(friendsRepository.save(any(Friends.class))).thenReturn(accepted);

            FriendResponseDTO result = friendService.acceptRequest(1, 2);

            assertThat(result.getStatus()).isEqualTo("accepted");
        }

        @Test
        @DisplayName("Sets status to accepted before saving")
        void acceptRequest_setsStatusAccepted() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
            when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

            Friends accepted = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
            when(friendsRepository.save(any(Friends.class))).thenReturn(accepted);

            friendService.acceptRequest(1, 2);

            ArgumentCaptor<Friends> captor = ArgumentCaptor.forClass(Friends.class);
            verify(friendsRepository).save(captor.capture());
            assertThat(captor.getValue().getStatus()).isEqualTo(Friends.FriendStatus.accepted);
        }

        @Test
        @DisplayName("Throws FriendRequestNotFoundException when friendship ID does not exist")
        void acceptRequest_requestNotFound_throwsFriendRequestNotFoundException() {
            when(friendsRepository.findById(999)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.acceptRequest(999, 2))
                    .isInstanceOf(FriendRequestNotFoundException.class);

            verify(friendsRepository, never()).save(any());
        }

        @Test
        @DisplayName("Throws UnauthorizedFriendActionException when current user is not the receiver")
        void acceptRequest_notReceiver_throwsUnauthorizedFriendActionException() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
            when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

            assertThatThrownBy(() -> friendService.acceptRequest(1, 3))
                    .isInstanceOf(UnauthorizedFriendActionException.class);

            verify(friendsRepository, never()).save(any());
        }

        @Test
        @DisplayName("Throws FriendRequestNotPendingException when friendship is already accepted")
        void acceptRequest_alreadyAccepted_throwsFriendRequestNotPendingException() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
            when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

            assertThatThrownBy(() -> friendService.acceptRequest(1, 2))
                    .isInstanceOf(FriendRequestNotPendingException.class);

            verify(friendsRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("rejectRequest()")
    class RejectRequestTests {

        @Test
        @DisplayName("Successfully rejects a pending request and returns success message")
        void rejectRequest_valid_returnsSuccessMessage() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
            when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

            String result = friendService.rejectRequest(1, 2);

            assertThat(result).isEqualTo("Friend request rejected successfully.");
            verify(friendsRepository).delete(friendship);
        }

        @Test
        @DisplayName("Calls repository.delete with the correct Friends object")
        void rejectRequest_deletesCorrectFriendship() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
            when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

            friendService.rejectRequest(1, 2);

            ArgumentCaptor<Friends> captor = ArgumentCaptor.forClass(Friends.class);
            verify(friendsRepository).delete(captor.capture());
            assertThat(captor.getValue().getFriendshipID()).isEqualTo(1);
        }

        @Test
        @DisplayName("Throws FriendRequestNotFoundException when friendship ID does not exist")
        void rejectRequest_requestNotFound_throwsFriendRequestNotFoundException() {
            when(friendsRepository.findById(999)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.rejectRequest(999, 2))
                    .isInstanceOf(FriendRequestNotFoundException.class);

            verify(friendsRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Throws UnauthorizedFriendActionException when current user is not the receiver")
        void rejectRequest_notReceiver_throwsUnauthorizedFriendActionException() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
            when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

            assertThatThrownBy(() -> friendService.rejectRequest(1, 3))
                    .isInstanceOf(UnauthorizedFriendActionException.class);

            verify(friendsRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Throws FriendRequestNotPendingException when friendship is already accepted")
        void rejectRequest_alreadyAccepted_throwsFriendRequestNotPendingException() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
            when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

            assertThatThrownBy(() -> friendService.rejectRequest(1, 2))
                    .isInstanceOf(FriendRequestNotPendingException.class);

            verify(friendsRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("unfriend()")
    class UnfriendTests {

        @Test
        @DisplayName("Successfully unfriends and returns success message")
        void unfriend_valid_returnsSuccessMessage() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.of(friendship));

            String result = friendService.unfriend(1, 2);

            assertThat(result).isEqualTo("Unfriended successfully.");
            verify(friendsRepository).delete(friendship);
        }

        @Test
        @DisplayName("Calls repository.delete with the correct Friends object")
        void unfriend_deletesCorrectFriendship() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.of(friendship));

            friendService.unfriend(1, 2);

            ArgumentCaptor<Friends> captor = ArgumentCaptor.forClass(Friends.class);
            verify(friendsRepository).delete(captor.capture());
            assertThat(captor.getValue().getFriendshipID()).isEqualTo(1);
        }

        @Test
        @DisplayName("Throws SelfFriendRequestException when currentUser equals targetUser")
        void unfriend_selfUnfriend_throwsSelfFriendRequestException() {
            assertThatThrownBy(() -> friendService.unfriend(1, 1))
                    .isInstanceOf(SelfFriendRequestException.class);

            verifyNoInteractions(userRepository, friendsRepository);
        }

        @Test
        @DisplayName("Throws UserNotFoundException when current user does not exist")
        void unfriend_currentUserNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.unfriend(1, 2))
                    .isInstanceOf(UserNotFoundException.class);

            verify(friendsRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Throws UserNotFoundException when target user does not exist")
        void unfriend_targetUserNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.unfriend(1, 2))
                    .isInstanceOf(UserNotFoundException.class);

            verify(friendsRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Throws FriendshipNotFoundException when no friendship exists between users")
        void unfriend_noFriendship_throwsFriendshipNotFoundException() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.unfriend(1, 2))
                    .isInstanceOf(FriendshipNotFoundException.class);

            verify(friendsRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Throws NotFriendsException when friendship exists but is still pending")
        void unfriend_pendingFriendship_throwsNotFriendsException() {
            Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.of(friendship));

            assertThatThrownBy(() -> friendService.unfriend(1, 2))
                    .isInstanceOf(NotFriendsException.class);

            verify(friendsRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("getFriends()")
    class GetFriendsTests {

        @Test
        @DisplayName("Returns list of accepted friends for a valid user")
        void getFriends_validUser_returnsList() {
            Friends f1 = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
            Friends f2 = buildFriendship(2, alice, charlie, Friends.FriendStatus.accepted);

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(friendsRepository.findAcceptedFriends(alice)).thenReturn(List.of(f1, f2));

            List<FriendResponseDTO> result = friendService.getFriends(1);

            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("Returns empty list when user has no accepted friends")
        void getFriends_noFriends_returnsEmptyList() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(friendsRepository.findAcceptedFriends(alice)).thenReturn(Collections.emptyList());

            List<FriendResponseDTO> result = friendService.getFriends(1);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Throws UserNotFoundException when userId does not exist")
        void getFriends_userNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(99)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.getFriends(99))
                    .isInstanceOf(UserNotFoundException.class);

            verify(friendsRepository, never()).findAcceptedFriends(any());
        }

        @Test
        @DisplayName("Maps all DTO fields correctly")
        void getFriends_correctDTOMapping() {
            Friends f = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);

            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(friendsRepository.findAcceptedFriends(alice)).thenReturn(List.of(f));

            List<FriendResponseDTO> result = friendService.getFriends(1);

            FriendResponseDTO dto = result.get(0);
            assertThat(dto.getFriendshipID()).isEqualTo(1);
            assertThat(dto.getUserID1()).isEqualTo(1);
            assertThat(dto.getUsername1()).isEqualTo("alice");
            assertThat(dto.getUserID2()).isEqualTo(2);
            assertThat(dto.getUsername2()).isEqualTo("bob");
            assertThat(dto.getStatus()).isEqualTo("accepted");
        }

        @Test
        @DisplayName("Passes correct User object to repository")
        void getFriends_passesCorrectUserToRepo() {
            when(userRepository.findById(1)).thenReturn(Optional.of(alice));
            when(friendsRepository.findAcceptedFriends(alice)).thenReturn(Collections.emptyList());

            friendService.getFriends(1);

            verify(friendsRepository).findAcceptedFriends(alice);
        }
    }

    @Nested
    @DisplayName("getPendingRequests()")
    class GetPendingRequestsTests {

        @Test
        @DisplayName("Returns list of pending requests for a valid user")
        void getPendingRequests_validUser_returnsList() {
            Friends f = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);

            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findByUserID2AndStatus(bob, Friends.FriendStatus.pending))
                    .thenReturn(List.of(f));

            List<FriendResponseDTO> result = friendService.getPendingRequests(2);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo("pending");
        }

        @Test
        @DisplayName("Returns empty list when user has no pending requests")
        void getPendingRequests_noPending_returnsEmptyList() {
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findByUserID2AndStatus(bob, Friends.FriendStatus.pending))
                    .thenReturn(Collections.emptyList());

            List<FriendResponseDTO> result = friendService.getPendingRequests(2);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Throws UserNotFoundException when userId does not exist")
        void getPendingRequests_userNotFound_throwsUserNotFoundException() {
            when(userRepository.findById(99)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> friendService.getPendingRequests(99))
                    .isInstanceOf(UserNotFoundException.class);

            verify(friendsRepository, never()).findByUserID2AndStatus(any(), any());
        }

        @Test
        @DisplayName("Only fetches requests where user is the receiver (userID2)")
        void getPendingRequests_onlyFetchesWhereUserIsReceiver() {
            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findByUserID2AndStatus(bob, Friends.FriendStatus.pending))
                    .thenReturn(Collections.emptyList());

            friendService.getPendingRequests(2);

            verify(friendsRepository).findByUserID2AndStatus(bob, Friends.FriendStatus.pending);
        }

        @Test
        @DisplayName("Maps all DTO fields correctly for pending request")
        void getPendingRequests_correctDTOMapping() {
            Friends f = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);

            when(userRepository.findById(2)).thenReturn(Optional.of(bob));
            when(friendsRepository.findByUserID2AndStatus(bob, Friends.FriendStatus.pending))
                    .thenReturn(List.of(f));

            List<FriendResponseDTO> result = friendService.getPendingRequests(2);

            FriendResponseDTO dto = result.get(0);
            assertThat(dto.getFriendshipID()).isEqualTo(1);
            assertThat(dto.getUserID1()).isEqualTo(1);
            assertThat(dto.getUsername1()).isEqualTo("alice");
            assertThat(dto.getUserID2()).isEqualTo(2);
            assertThat(dto.getUsername2()).isEqualTo("bob");
            assertThat(dto.getStatus()).isEqualTo("pending");
        }
    }

    private Friends buildFriendship(Integer id, User user1, User user2, Friends.FriendStatus status) {
        Friends f = new Friends();
        f.setFriendshipID(id);
        f.setUserID1(user1);
        f.setUserID2(user2);
        f.setStatus(status);
        return f;
    }
}