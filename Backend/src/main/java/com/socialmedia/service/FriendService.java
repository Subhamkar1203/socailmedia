package com.socialmedia.service;

import com.socialmedia.dto.FriendResponseDTO;

import java.util.List;
import java.util.Map;

public interface FriendService {

    FriendResponseDTO sendRequest(Integer senderID, Integer receiverID);

    FriendResponseDTO acceptRequest(Integer friendshipID, Integer currentUserID);

    String rejectRequest(Integer friendshipID, Integer currentUserID);

    String unfriend(Integer currentUserID, Integer targetUserID);

    List<FriendResponseDTO> getFriends(Integer userID);

    List<FriendResponseDTO> getPendingRequests(Integer userID);

    List<FriendResponseDTO> getSentRequests(Integer userID);

    Map<String, Object> getFriendStatus(Integer user1ID, Integer user2ID);

    List<Integer> getFriendIds(Integer userID);

    Map<String, Object> findFriendByName(String username, Integer currentUserID);

    Map<String, Object> findFriendByEmail(String email, Integer currentUserID);
}
