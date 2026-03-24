package com.socialmedia.service.impl;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.entity.Friends;
import com.socialmedia.entity.User;
import com.socialmedia.repository.FriendsRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FriendServiceImpl implements FriendService {

    @Autowired
    private FriendsRepository friendsRepository;

    @Autowired
    private UserRepository userRepository;

    // ── Helper: Friends entity → DTO ─────────────────────────────────────────
    private FriendResponseDTO toDTO(Friends f) {
        return new FriendResponseDTO(
                f.getFriendshipID(),
                f.getUserID1().getUserID(),
                f.getUserID1().getUsername(),
                f.getUserID2().getUserID(),
                f.getUserID2().getUsername(),
                f.getStatus().name());
    }

    // ── 1. Send Friend Request ────────────────────────────────────────────────
    @Override
    public FriendResponseDTO sendRequest(Integer senderID, Integer receiverID) {

        User sender = userRepository.findById(senderID)
                .orElseThrow(() -> new RuntimeException("Sender not found: " + senderID));

        User receiver = userRepository.findById(receiverID)
                .orElseThrow(() -> new RuntimeException("Receiver not found: " + receiverID));

        Optional<Friends> existing = friendsRepository.findFriendship(sender, receiver);
        if (existing.isPresent()) {
            throw new RuntimeException("Friend request already exists or users are already friends.");
        }

        Friends request = new Friends();
        request.setUserID1(sender);
        request.setUserID2(receiver);
        request.setStatus(Friends.FriendStatus.pending);

        return toDTO(friendsRepository.save(request));
    }

    // ── 2. Accept Friend Request ──────────────────────────────────────────────
    @Override
    public FriendResponseDTO acceptRequest(Integer friendshipID, Integer currentUserID) {

        Friends friendship = friendsRepository.findById(friendshipID)
                .orElseThrow(() -> new RuntimeException("Friend request not found: " + friendshipID));

        if (!friendship.getUserID2().getUserID().equals(currentUserID)) {
            throw new RuntimeException("Only the receiver can accept this request.");
        }
        if (friendship.getStatus() != Friends.FriendStatus.pending) {
            throw new RuntimeException("Request is not in pending state.");
        }

        friendship.setStatus(Friends.FriendStatus.accepted);
        return toDTO(friendsRepository.save(friendship));
    }

    // ── 3. Reject Friend Request ──────────────────────────────────────────────
    @Override
    public String rejectRequest(Integer friendshipID, Integer currentUserID) {

        Friends friendship = friendsRepository.findById(friendshipID)
                .orElseThrow(() -> new RuntimeException("Friend request not found: " + friendshipID));

        if (!friendship.getUserID2().getUserID().equals(currentUserID)) {
            throw new RuntimeException("Only the receiver can reject this request.");
        }
        if (friendship.getStatus() != Friends.FriendStatus.pending) {
            throw new RuntimeException("Request is not in pending state.");
        }

        friendsRepository.delete(friendship);
        return "Friend request rejected successfully.";
    }

    // ── 4. Unfriend ───────────────────────────────────────────────────────────
    @Override
    public String unfriend(Integer currentUserID, Integer targetUserID) {

        User currentUser = userRepository.findById(currentUserID)
                .orElseThrow(() -> new RuntimeException("User not found: " + currentUserID));

        User targetUser = userRepository.findById(targetUserID)
                .orElseThrow(() -> new RuntimeException("User not found: " + targetUserID));

        Friends friendship = friendsRepository.findFriendship(currentUser, targetUser)
                .orElseThrow(() -> new RuntimeException("No friendship exists between these users."));

        if (friendship.getStatus() != Friends.FriendStatus.accepted) {
            throw new RuntimeException("Users are not friends yet.");
        }

        friendsRepository.delete(friendship);
        return "Unfriended successfully.";
    }

    // ── 5. Get All Friends ────────────────────────────────────────────────────
    @Override
    public List<FriendResponseDTO> getFriends(Integer userID) {

        User user = userRepository.findById(userID)
                .orElseThrow(() -> new RuntimeException("User not found: " + userID));

        return friendsRepository.findAcceptedFriends(user)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── 6. Get Pending Requests (received by this user) ───────────────────────
    @Override
    public List<FriendResponseDTO> getPendingRequests(Integer userID) {

        User user = userRepository.findById(userID)
                .orElseThrow(() -> new RuntimeException("User not found: " + userID));

        return friendsRepository.findByUserID2AndStatus(user, Friends.FriendStatus.pending)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}