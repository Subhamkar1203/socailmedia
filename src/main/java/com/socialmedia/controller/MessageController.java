package com.socialmedia.controller;

import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.dto.MessageDTO;

import com.socialmedia.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public MessageDTO sendMessage(@RequestBody MessageRequestDTO request) {
        return messageService.sendMessage(request);
    }

    @GetMapping("/{userId}")
    public List<MessageDTO> getMessages(@PathVariable Integer userId) {
        return messageService.getMessagesForUser(userId);
    }

    @GetMapping("/chat")
    public List<MessageDTO> getConversation(
            @RequestParam Integer user1,
            @RequestParam Integer user2) {

        return messageService.getConversation(user1, user2);
    }
}