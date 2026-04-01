package com.socialmedia.service.impl;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.entity.Friends;
import com.socialmedia.entity.User;
import com.socialmedia.exception.*;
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

    private FriendResponseDTO toDTO(Friends f) {
        FriendResponseDTO dto = new FriendResponseDTO();
        dto.setFriendshipID(f.getFriendshipID());
        dto.setUserID1(f.getUserID1().getUserID());
        dto.setUsername1(f.getUserID1().getUsername());
        dto.setUserID2(f.getUserID2().getUserID());
        dto.setUsername2(f.getUserID2().getUsername());
        dto.setStatus(f.getStatus().name());
        return dto;
    }

    @Override
    public FriendResponseDTO sendRequest(Integer senderID, Integer receiverID) {

        if (senderID.equals(receiverID)) {
            throw new SelfFriendRequestException();
        }

        User sender = userRepository.findById(senderID)
                .orElseThrow(() -> new UserNotFoundException(senderID));

        User receiver = userRepository.findById(receiverID)
                .orElseThrow(() -> new UserNotFoundException(receiverID));

        Optional<Friends> existing = friendsRepository.findFriendship(sender, receiver);
        if (existing.isPresent()) {
            if (existing.get().getStatus() == Friends.FriendStatus.accepted) {
                throw new AlreadyFriendsException();
            } else {
                throw new FriendRequestAlreadyExistsException();
            }
        }
        Integer newId = friendsRepository.getMaxId() + 1;

        Friends request = new Friends();
        request.setFriendshipID(newId);
        request.setUserID1(sender);
        request.setUserID2(receiver);
        request.setStatus(Friends.FriendStatus.pending);

        return toDTO(friendsRepository.save(request));
    }

    @Override
    public FriendResponseDTO acceptRequest(Integer friendshipID, Integer currentUserID) {

        Friends friendship = friendsRepository.findById(friendshipID)
                .orElseThrow(() -> new FriendRequestNotFoundException(friendshipID));

        if (!friendship.getUserID2().getUserID().equals(currentUserID)) {
            throw new UnauthorizedFriendActionException("accept");
        }

        if (friendship.getStatus() != Friends.FriendStatus.pending) {
            throw new FriendRequestNotPendingException();
        }

        friendship.setStatus(Friends.FriendStatus.accepted);
        return toDTO(friendsRepository.save(friendship));
    }

    @Override
    public String rejectRequest(Integer friendshipID, Integer currentUserID) {

        Friends friendship = friendsRepository.findById(friendshipID)
                .orElseThrow(() -> new FriendRequestNotFoundException(friendshipID));

        if (!friendship.getUserID2().getUserID().equals(currentUserID)) {
            throw new UnauthorizedFriendActionException("reject");
        }

        if (friendship.getStatus() != Friends.FriendStatus.pending) {
            throw new FriendRequestNotPendingException();
        }

        friendsRepository.delete(friendship);
        return "Friend request rejected successfully.";
    }

    @Override
    public String unfriend(Integer currentUserID, Integer targetUserID) {

        if (currentUserID.equals(targetUserID)) {
            throw new SelfFriendRequestException();
        }

        User currentUser = userRepository.findById(currentUserID)
                .orElseThrow(() -> new UserNotFoundException(currentUserID));

        User targetUser = userRepository.findById(targetUserID)
                .orElseThrow(() -> new UserNotFoundException(targetUserID));

        Friends friendship = friendsRepository.findFriendship(currentUser, targetUser)
                .orElseThrow(FriendshipNotFoundException::new);

        if (friendship.getStatus() != Friends.FriendStatus.accepted) {
            throw new NotFriendsException();
        }

        friendsRepository.delete(friendship);
        return "Unfriended successfully.";
    }

    @Override
    public List<FriendResponseDTO> getFriends(Integer userID) {

        User user = userRepository.findById(userID)
                .orElseThrow(() -> new UserNotFoundException(userID));

        return friendsRepository.findAcceptedFriends(user)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FriendResponseDTO> getPendingRequests(Integer userID) {

        User user = userRepository.findById(userID)
                .orElseThrow(() -> new UserNotFoundException(userID));

        return friendsRepository.findByUserID2AndStatus(user, Friends.FriendStatus.pending)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}