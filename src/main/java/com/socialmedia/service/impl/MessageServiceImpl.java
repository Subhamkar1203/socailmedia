package com.socialmedia.service.impl;

import com.socialmedia.dto.MessageDTO;
import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.entity.Message;
import com.socialmedia.entity.User;
import com.socialmedia.exception.*;
import com.socialmedia.repository.MessageRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.MessageService;

import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    private static final int MAX_MESSAGE_LENGTH = 1000;

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public MessageServiceImpl(MessageRepository messageRepository,
                              UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }


    private MessageDTO toDTO(Message m, Integer currentUserId) {
        return MessageDTO.builder()
                .messageId(m.getMessageID())

                .senderId(m.getSender().getUserID())
                .senderUsername(m.getSender().getUsername())

                .receiverId(m.getReceiver().getUserID())
                .receiverUsername(m.getReceiver().getUsername())

                .content(m.getMessageText())
                .createdAt(m.getTimestamp().toLocalDateTime())
                .isMine(m.getSender().getUserID().equals(currentUserId))

                .build();
    }


    @Override
    public MessageDTO sendMessage(MessageRequestDTO request) {

        if (request.getSenderID().equals(request.getReceiverID())) {
            throw new SelfMessageException();
        }

        if (request.getMessageText() == null ||
                request.getMessageText().trim().isEmpty()) {
            throw new EmptyMessageException();
        }

        if (request.getMessageText().trim().length() > MAX_MESSAGE_LENGTH) {
            throw new MessageTooLongException(MAX_MESSAGE_LENGTH);
        }

        User sender = userRepository.findById(request.getSenderID())
                .orElseThrow(() -> new UserNotFoundException(request.getSenderID()));

        User receiver = userRepository.findById(request.getReceiverID())
                .orElseThrow(() -> new UserNotFoundException(request.getReceiverID()));


        int generatedID = (int) (Instant.now().toEpochMilli() % Integer.MAX_VALUE);

        Message message = new Message();
        message.setMessageID(generatedID);
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setMessageText(request.getMessageText().trim());
        message.setTimestamp(Timestamp.from(Instant.now()));

        Message saved = messageRepository.save(message);

        return toDTO(saved, request.getSenderID());
    }


    @Override
    public List<MessageDTO> getConversation(Integer user1ID, Integer user2ID) {

        if (user1ID.equals(user2ID)) {
            throw new SelfMessageException();
        }

        User user1 = userRepository.findById(user1ID)
                .orElseThrow(() -> new UserNotFoundException(user1ID));

        User user2 = userRepository.findById(user2ID)
                .orElseThrow(() -> new UserNotFoundException(user2ID));

        return messageRepository.findConversation(user1, user2)
                .stream()
                .map(m -> toDTO(m, user1ID))
                .collect(Collectors.toList());
    }


    @Override
    public List<MessageDTO> getMessagesForUser(Integer userId) {

        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        List<Message> messages = messageRepository.findMessagesForUser(userId);

        return messages.stream()
                .map(m -> toDTO(m, userId))
                .collect(Collectors.toList());
    }
}