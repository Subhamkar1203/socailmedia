package com.socialmedia.service.impl;

import com.socialmedia.dto.MessageDTO;
import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.entity.Message;
import com.socialmedia.entity.User;
import com.socialmedia.exception.*;
import com.socialmedia.repository.MessageRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.MessageService;
import com.socialmedia.service.NotificationService;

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
    private final NotificationService notificationService;

    public MessageServiceImpl(MessageRepository messageRepository,
            UserRepository userRepository,
            NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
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

        if (request.getSenderId().equals(request.getReceiverId())) {
            throw new SelfMessageException();
        }

        if (request.getContent() == null ||
                request.getContent().trim().isEmpty()) {
            throw new EmptyMessageException();
        }

        if (request.getContent().trim().length() > MAX_MESSAGE_LENGTH) {
            throw new MessageTooLongException(MAX_MESSAGE_LENGTH);
        }

        User sender = userRepository.findById(request.getSenderId())
                .orElseThrow(() -> new UserNotFoundException(request.getSenderId()));

        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new UserNotFoundException(request.getReceiverId()));

        Integer maxId = messageRepository.findMaxMessageId();
        int generatedID = (maxId == null) ? 1000001 : maxId + 1;

        Message message = new Message();
        message.setMessageID(generatedID);
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setMessageText(request.getContent().trim());
        message.setTimestamp(Timestamp.from(Instant.now()));

        Message saved = messageRepository.save(message);

        notificationService.createNotification(
                receiver.getUserID(),
                "A new notification from " + sender.getUsername());

        return toDTO(saved, request.getSenderId());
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

    @Override
    public MessageDTO getMessageForUser(Integer userId, Integer messageId) {

        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        Message message = messageRepository.findVisibleMessageForUser(userId, messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found for user: " + messageId));

        return toDTO(message, userId);
    }

    @Override
    public List<MessageDTO> getMessagesBySender(Integer senderId) {

        userRepository.findById(senderId)
                .orElseThrow(() -> new UserNotFoundException(senderId));

        return messageRepository.findBySenderId(senderId)
                .stream()
                .map(m -> toDTO(m, senderId))
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageDTO> getMessagesByReceiver(Integer receiverId) {

        userRepository.findById(receiverId)
                .orElseThrow(() -> new UserNotFoundException(receiverId));

        return messageRepository.findByReceiverId(receiverId)
                .stream()
                .map(m -> toDTO(m, receiverId))
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageDTO> getMessagesByParticipants(Integer senderId, Integer receiverId, Integer currentUserId) {

        userRepository.findById(senderId)
                .orElseThrow(() -> new UserNotFoundException(senderId));
        userRepository.findById(receiverId)
                .orElseThrow(() -> new UserNotFoundException(receiverId));
        userRepository.findById(currentUserId)
                .orElseThrow(() -> new UserNotFoundException(currentUserId));

        return messageRepository.findBySenderAndReceiver(senderId, receiverId)
                .stream()
                .map(m -> toDTO(m, currentUserId))
                .collect(Collectors.toList());
    }
}
