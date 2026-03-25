package com.socialmedia.controller;

import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.dto.MessageResponseDTO;
import com.socialmedia.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    // ── POST /messages/send ───────────────────────────────────────────────────
    // Body (JSON): { "senderID": 1, "receiverID": 2, "messageText": "Hello!" }
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody MessageRequestDTO request) {
        try {
            MessageResponseDTO response = messageService.sendMessage(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── GET /messages/{user1}/{user2} ─────────────────────────────────────────
    @GetMapping("/{user1}/{user2}")
    public ResponseEntity<?> getConversation(
            @PathVariable Integer user1,
            @PathVariable Integer user2) {
        try {
            List<MessageResponseDTO> conversation = messageService.getConversation(user1, user2);
            return ResponseEntity.ok(conversation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}