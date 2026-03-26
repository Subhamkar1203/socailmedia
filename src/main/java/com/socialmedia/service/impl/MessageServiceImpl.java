package com.socialmedia.service.impl;

import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.dto.MessageResponseDTO;
import com.socialmedia.entity.Message;
import com.socialmedia.entity.User;
import com.socialmedia.exception.*;
import com.socialmedia.repository.MessageRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    private static final int MAX_MESSAGE_LENGTH = 1000;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    // ── Helper: Message entity → DTO ─────────────────────────────────────────
    private MessageResponseDTO toDTO(Message m) {
        MessageResponseDTO dto = new MessageResponseDTO();
        dto.setMessageID(m.getMessageID());
        dto.setSenderID(m.getSender().getUserID());
        dto.setSenderUsername(m.getSender().getUsername());
        dto.setReceiverID(m.getReceiver().getUserID());
        dto.setReceiverUsername(m.getReceiver().getUsername());
        dto.setMessageText(m.getMessageText());
        dto.setTimestamp(m.getTimestamp());
        return dto;
    }

    // ── 1. Send Message ───────────────────────────────────────────────────────
    @Override
    public MessageResponseDTO sendMessage(MessageRequestDTO request) {

        // Cannot message self
        if (request.getSenderID().equals(request.getReceiverID())) {
            throw new SelfMessageException();
        }

        // Message cannot be empty
        if (request.getMessageText() == null || request.getMessageText().trim().isEmpty()) {
            throw new EmptyMessageException();
        }

        // Message cannot exceed max length
        if (request.getMessageText().trim().length() > MAX_MESSAGE_LENGTH) {
            throw new MessageTooLongException(MAX_MESSAGE_LENGTH);
        }

        User sender = userRepository.findById(request.getSenderID())
                .orElseThrow(() -> new UserNotFoundException(request.getSenderID()));

        User receiver = userRepository.findById(request.getReceiverID())
                .orElseThrow(() -> new UserNotFoundException(request.getReceiverID()));

        // Generate unique messageID from current timestamp
        int generatedID = (int) (Instant.now().toEpochMilli() % Integer.MAX_VALUE);

        Message message = new Message();
        message.setMessageID(generatedID);
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setMessageText(request.getMessageText().trim());
        message.setTimestamp(Timestamp.from(Instant.now()));

        return toDTO(messageRepository.save(message));
    }

    // ── 2. Get Conversation ───────────────────────────────────────────────────
    @Override
    public List<MessageResponseDTO> getConversation(Integer user1ID, Integer user2ID) {

        // Cannot get conversation with self
        if (user1ID.equals(user2ID)) {
            throw new SelfMessageException();
        }

        User user1 = userRepository.findById(user1ID)
                .orElseThrow(() -> new UserNotFoundException(user1ID));

        User user2 = userRepository.findById(user2ID)
                .orElseThrow(() -> new UserNotFoundException(user2ID));

        return messageRepository.findConversation(user1, user2)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}