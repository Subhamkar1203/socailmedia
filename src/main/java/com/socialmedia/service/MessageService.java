package com.socialmedia.service;

import com.socialmedia.dto.MessageRequestDTO;
import com.socialmedia.dto.MessageResponseDTO;

import java.util.List;

public interface MessageService {

    MessageResponseDTO sendMessage(MessageRequestDTO request);

    List<MessageResponseDTO> getConversation(Integer user1ID, Integer user2ID);
}