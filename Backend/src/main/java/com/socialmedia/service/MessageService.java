package com.socialmedia.service;

import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.dto.MessageDTO;

import java.util.List;

public interface MessageService {

    MessageDTO sendMessage(MessageRequestDTO request);

    List<MessageDTO> getMessagesForUser(Integer userId);

    List<MessageDTO> getConversation(Integer user1ID, Integer user2ID);

    List<MessageDTO> getSentMessages(Integer userId);

    List<MessageDTO> getReceivedMessages(Integer userId);

    List<MessageDTO> getLatestMessages(Integer userId);
}
