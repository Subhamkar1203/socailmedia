package com.socialmedia.service;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.entity.Friends;
import com.socialmedia.entity.User;
import com.socialmedia.exception.*;
import com.socialmedia.repository.FriendsRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.impl.FriendServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class FriendServiceTest {

    @Mock
    private FriendsRepository friendsRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FriendServiceImpl friendService;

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

    @Test
    void sendRequest_valid_returnsPendingDTO() {
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(userRepository.findById(2)).thenReturn(Optional.of(bob));
        when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.empty());
        when(friendsRepository.getMaxId()).thenReturn(0);

        Friends saved = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
        when(friendsRepository.save(any())).thenReturn(saved);

        FriendResponseDTO result = friendService.sendRequest(1, 2);

        assertThat(result.getStatus()).isEqualTo("pending");
        assertThat(result.getUsername1()).isEqualTo("alice");
    }

    @Test
    void sendRequest_selfRequest_throws() {
        assertThatThrownBy(() -> friendService.sendRequest(1, 1))
                .isInstanceOf(SelfFriendRequestException.class);

        verifyNoInteractions(userRepository, friendsRepository);
    }

    @Test
    void sendRequest_alreadyFriends_throws() {
        Friends existing = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(userRepository.findById(2)).thenReturn(Optional.of(bob));
        when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> friendService.sendRequest(1, 2))
                .isInstanceOf(AlreadyFriendsException.class);
    }

    @Test
    void acceptRequest_valid_setsStatusAccepted() {
        Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
        when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

        Friends accepted = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
        when(friendsRepository.save(any())).thenReturn(accepted);

        FriendResponseDTO result = friendService.acceptRequest(1, 2);

        assertThat(result.getStatus()).isEqualTo("accepted");
        verify(friendsRepository).save(friendship);
    }

    @Test
    void acceptRequest_notReceiver_throws() {
        Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
        when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

        assertThatThrownBy(() -> friendService.acceptRequest(1, 99))
                .isInstanceOf(UnauthorizedFriendActionException.class);
    }

    @Test
    void rejectRequest_valid_deletesAndReturnsMessage() {
        Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.pending);
        when(friendsRepository.findById(1)).thenReturn(Optional.of(friendship));

        String result = friendService.rejectRequest(1, 2);

        assertThat(result).isEqualTo("Friend request rejected successfully.");
        verify(friendsRepository).delete(friendship);
    }

    @Test
    void unfriend_valid_deletesAndReturnsMessage() {
        Friends friendship = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(userRepository.findById(2)).thenReturn(Optional.of(bob));
        when(friendsRepository.findFriendship(alice, bob)).thenReturn(Optional.of(friendship));

        String result = friendService.unfriend(1, 2);

        assertThat(result).isEqualTo("Unfriended successfully.");
        verify(friendsRepository).delete(friendship);
    }

    @Test
    void getFriends_validUser_returnsMappedList() {
        Friends f = buildFriendship(1, alice, bob, Friends.FriendStatus.accepted);
        when(userRepository.findById(1)).thenReturn(Optional.of(alice));
        when(friendsRepository.findAcceptedFriends(alice)).thenReturn(List.of(f));

        List<FriendResponseDTO> result = friendService.getFriends(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername2()).isEqualTo("bob");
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