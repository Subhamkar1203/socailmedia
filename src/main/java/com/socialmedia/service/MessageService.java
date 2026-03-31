package com.socialmedia.service;

import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.dto.MessageDTO;

import java.util.List;

public interface MessageService {

    MessageDTO sendMessage(MessageRequestDTO request);

    List<MessageDTO> getMessagesForUser(Integer userId);

    MessageDTO getMessageForUser(Integer userId, Integer messageId);

    List<MessageDTO> getMessagesBySender(Integer senderId);

    List<MessageDTO> getMessagesByReceiver(Integer receiverId);

    List<MessageDTO> getMessagesByParticipants(Integer senderId, Integer receiverId, Integer currentUserId);

    List<MessageDTO> getConversation(Integer user1ID, Integer user2ID);
}
