package com.socialmedia.controller;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    @Autowired
    private FriendService friendService;

    @GetMapping("/{userID}")
    public ResponseEntity<?> getFriends(@PathVariable Integer userID) {
        try {
            List<FriendResponseDTO> friends = friendService.getFriends(userID);
            return ResponseEntity.ok(friends);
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

    @GetMapping("/sent-requests/{userID}")
    public ResponseEntity<?> getSentRequests(@PathVariable Integer userID) {
        try {
            return ResponseEntity.ok(friendService.getSentRequests(userID));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/status")
    public ResponseEntity<?> getFriendStatus(@RequestParam Integer user1, @RequestParam Integer user2) {
        try {
            Map<String, Object> status = friendService.getFriendStatus(user1, user2);
            return ResponseEntity.ok(status);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/ids/{userID}")
    public ResponseEntity<?> getFriendIds(@PathVariable Integer userID) {
        try {
            return ResponseEntity.ok(friendService.getFriendIds(userID));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/search/name/{username}")
    public ResponseEntity<?> findFriendByName(@PathVariable String username,
                                              @RequestParam(required = false) Integer currentUserID) {
        try {
            return ResponseEntity.ok(friendService.findFriendByName(username, currentUserID));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/search/email/{email}")
    public ResponseEntity<?> findFriendByEmail(@PathVariable String email,
                                               @RequestParam(required = false) Integer currentUserID) {
        try {
            return ResponseEntity.ok(friendService.findFriendByEmail(email, currentUserID));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
