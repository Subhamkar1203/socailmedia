package com.socialmedia.controller;

import com.socialmedia.dto.FriendResponseDTO;
import com.socialmedia.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/friends")
public class FriendController {

    @Autowired
    private FriendService friendService;

    // ── POST /friends/request/{userId}?senderID=1 ─────────────────────────────
    @PostMapping("/request/{userId}")
    public ResponseEntity<?> sendRequest(
            @PathVariable Integer userId,
            @RequestParam Integer senderID) {
        try {
            FriendResponseDTO response = friendService.sendRequest(senderID, userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── POST /friends/accept/{friendRequestId}?currentUserID=2 ────────────────
    @PostMapping("/accept/{friendRequestId}")
    public ResponseEntity<?> acceptRequest(
            @PathVariable Integer friendRequestId,
            @RequestParam Integer currentUserID) {
        try {
            FriendResponseDTO response = friendService.acceptRequest(friendRequestId, currentUserID);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── POST /friends/reject/{friendRequestId}?currentUserID=2 ───────────────
    @PostMapping("/reject/{friendRequestId}")
    public ResponseEntity<?> rejectRequest(
            @PathVariable Integer friendRequestId,
            @RequestParam Integer currentUserID) {
        try {
            String message = friendService.rejectRequest(friendRequestId, currentUserID);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── POST /friends/unfriend/{userId}?currentUserID=1 ──────────────────────
    @PostMapping("/unfriend/{userId}")
    public ResponseEntity<?> unfriend(
            @PathVariable Integer userId,
            @RequestParam Integer currentUserID) {
        try {
            String message = friendService.unfriend(currentUserID, userId);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── GET /friends?userID=1 ─────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<?> getFriends(@RequestParam Integer userID) {
        try {
            List<FriendResponseDTO> friends = friendService.getFriends(userID);
            return ResponseEntity.ok(friends);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── GET /friends/requests?userID=2 ───────────────────────────────────────
    @GetMapping("/requests")
    public ResponseEntity<?> getPendingRequests(@RequestParam Integer userID) {
        try {
            List<FriendResponseDTO> requests = friendService.getPendingRequests(userID);
            return ResponseEntity.ok(requests);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}