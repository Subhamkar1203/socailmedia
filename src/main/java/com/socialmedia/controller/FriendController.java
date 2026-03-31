package com.socialmedia.controller;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    @Autowired
    private FriendService friendService;

    @GetMapping
    public ResponseEntity<?> searchFriends(
            @RequestParam(required = false) Integer userID,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        try {
            List<FriendResponseDTO> friends = friendService.searchFriends(userID, search, status);
            return ResponseEntity.ok(friends);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{userID}")
    public ResponseEntity<?> getFriends(@PathVariable Integer userID) {
        try {
            List<FriendResponseDTO> friends = friendService.getFriends(userID);
            return ResponseEntity.ok(friends);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{userID}/{friendID}")
    public ResponseEntity<?> getFriendRecord(
            @PathVariable Integer userID,
            @PathVariable Integer friendID) {
        try {
            FriendResponseDTO friend = friendService.getFriendRecord(userID, friendID);
            return ResponseEntity.ok(friend);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/request/{senderID}/{receiverID}")
    public ResponseEntity<?> sendRequest(
            @PathVariable Integer senderID,
            @PathVariable Integer receiverID) {
        try {
            FriendResponseDTO response = friendService.sendRequest(senderID, receiverID);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/accept/{friendRequestId}/{currentUserID}")
    public ResponseEntity<?> acceptRequest(
            @PathVariable Integer friendRequestId,
            @PathVariable Integer currentUserID) {
        try {
            FriendResponseDTO response = friendService.acceptRequest(friendRequestId, currentUserID);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/reject/{friendRequestId}/{currentUserID}")
    public ResponseEntity<?> rejectRequest(
            @PathVariable Integer friendRequestId,
            @PathVariable Integer currentUserID) {
        try {
            String message = friendService.rejectRequest(friendRequestId, currentUserID);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/unfriend/{currentUserID}/{targetUserID}")
    public ResponseEntity<?> unfriend(
            @PathVariable Integer currentUserID,
            @PathVariable Integer targetUserID) {
        try {
            String message = friendService.unfriend(currentUserID, targetUserID);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/requests/{userID}")
    public ResponseEntity<?> getPendingRequests(@PathVariable Integer userID) {
        try {
            List<FriendResponseDTO> requests = friendService.getPendingRequests(userID);
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
