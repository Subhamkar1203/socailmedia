package com.socialmedia.controller;

import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.dto.MessageDTO;

import com.socialmedia.service.MessageService;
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

    @GetMapping("/sent/{userId}")
    public List<MessageDTO> getSentMessages(@PathVariable Integer userId) {
        return messageService.getSentMessages(userId);
    }

    @GetMapping("/received/{userId}")
    public List<MessageDTO> getReceivedMessages(@PathVariable Integer userId) {
        return messageService.getReceivedMessages(userId);
    }

    @GetMapping("/latest/{userId}")
    public List<MessageDTO> getLatestMessages(@PathVariable Integer userId) {
        return messageService.getLatestMessages(userId);
    }
}
