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

    @GetMapping
    public List<MessageDTO> getMessagesByFilters(
            @RequestParam(required = false) Integer senderId,
            @RequestParam(required = false) Integer receiverId,
            @RequestParam(required = false) Integer currentUserId) {

        if (senderId != null && receiverId != null) {
            Integer viewingUserId = (currentUserId != null) ? currentUserId : senderId;
            return messageService.getMessagesByParticipants(senderId, receiverId, viewingUserId);
        }

        if (senderId != null) {
            return messageService.getMessagesBySender(senderId);
        }

        if (receiverId != null) {
            return messageService.getMessagesByReceiver(receiverId);
        }

        throw new RuntimeException("At least one filter parameter is required.");
    }

    @GetMapping("/{userId}")
    public List<MessageDTO> getMessages(@PathVariable Integer userId) {
        return messageService.getMessagesForUser(userId);
    }

    @GetMapping("/{userId}/{messageId}")
    public MessageDTO getMessageForUser(
            @PathVariable Integer userId,
            @PathVariable Integer messageId) {
        return messageService.getMessageForUser(userId, messageId);
    }

    @GetMapping("/chat")
    public List<MessageDTO> getConversation(
            @RequestParam Integer user1,
            @RequestParam Integer user2) {

        return messageService.getConversation(user1, user2);
    }
}
