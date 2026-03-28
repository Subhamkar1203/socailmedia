package com.socialmedia.service.impl;

import com.socialmedia.dto.*;
import com.socialmedia.entity.Comments;
import com.socialmedia.entity.Message;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.exception.*;
import com.socialmedia.repository.CommentRepository;
import com.socialmedia.repository.MessageRepository;
import com.socialmedia.repository.PostsRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.CommentService;
import com.socialmedia.service.MessageService;

import com.socialmedia.service.PostsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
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
                .map(m -> toDTO(m, user1ID)) // 🔥 important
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

    @Slf4j
    @Service
    @RequiredArgsConstructor
    public static class CommentServiceImpl implements CommentService {

        private final CommentRepository commentRepository;
        private final PostsRepository postsRepository;
        private final UserRepository userRepository;

        @Override
        @Transactional
        public CommentResponseDTO addComment(CommentRequestDTO requestDTO) {

            Posts post = postsRepository.findById(requestDTO.getPostId())
                    .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

            User user = userRepository.findById(requestDTO.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            Integer newId = commentRepository.findMaxCommentId() + 1;

            Comments comment = new Comments();
            comment.setCommentId(newId);
            comment.setPost(post);
            comment.setUser(user);
            comment.setCommentText(requestDTO.getCommentText());
            comment.setTimestamp(LocalDateTime.now());

            return toDTO(commentRepository.save(comment));
        }

        @Override
        @Transactional(readOnly = true)
        public List<CommentResponseDTO> getCommentsByPost(Integer postId) {
            return commentRepository.findByPostIdWithUser(postId)
                    .stream()
                    .map(this::toDTO)
                    .toList();
        }

        private CommentResponseDTO toDTO(Comments c) {
            return CommentResponseDTO.builder()
                    .commentId(c.getCommentId())
                    .postId(c.getPost().getPostID())
                    .userId(c.getUser().getUserID())
                    .username(c.getUser().getUsername())
                    .commentText(c.getCommentText())
                    .timestamp(c.getTimestamp())
                    .build();
        }
    }

    @Service
    public static class PostsServiceImpl implements PostsService {

        @Autowired
        private PostsRepository postsRepository;

        @Autowired
        private UserRepository userRepository;

        private PostsResponseDTO toDTO(Posts post) {
            return PostsResponseDTO.builder()
                    .postID(post.getPostID())
                    .content(post.getContent())
                    .timestamp(post.getTimestamp())
                    .userID(post.getUser().getUserID())
                    .username(post.getUser().getUsername())
                    .build();
        }


        @Override
        public String savePost(PostsDTO postDTO) {
            User user = userRepository.findById(postDTO.getUserID())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Integer nextId = postsRepository.findMaxPostId() + 1;

            Posts post = Posts.builder()
                    .postID(nextId)
                    .content(postDTO.getContent())
                    .user(user)
                    .timestamp(LocalDateTime.now())
                    .build();

            postsRepository.save(post);
            return user.getUsername() + "'s post saved successfully";
        }

        @Override
        public PostsResponseDTO getParticular(Integer postID) {
            Posts post = postsRepository.findById(postID)
                    .orElseThrow(() -> new RuntimeException("Post not found"));
            return toDTO(post);
        }

        @Override
        public List<PostsResponseDTO> getAll(Integer userID) {
            return postsRepository.findByUser_UserID(userID)
                    .stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList());
        }

        @Override
        public List<PostsResponseDTO> getAllPosts() {
            return postsRepository.findAll()
                    .stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList());
        }

        @Override
        public String deleteParticular(Integer postID) {
            Posts post = postsRepository.findById(postID)
                    .orElseThrow(() -> new RuntimeException("Post not found"));
            postsRepository.delete(post);
            return String.format("Post %d deleted successfully", postID);
        }
    }
}