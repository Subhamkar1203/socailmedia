package com.socialmedia.service;

import com.socialmedia.dto.FriendResponseDTO;

import java.util.List;

public interface FriendService {

    FriendResponseDTO sendRequest(Integer senderID, Integer receiverID);

    FriendResponseDTO acceptRequest(Integer friendshipID, Integer currentUserID);

    String rejectRequest(Integer friendshipID, Integer currentUserID);

    String unfriend(Integer currentUserID, Integer targetUserID);

    List<FriendResponseDTO> getFriends(Integer userID);

    FriendResponseDTO getFriendRecord(Integer userID, Integer friendID);

    List<FriendResponseDTO> searchFriends(Integer userID, String search, String status);

    List<FriendResponseDTO> getPendingRequests(Integer userID);
}
