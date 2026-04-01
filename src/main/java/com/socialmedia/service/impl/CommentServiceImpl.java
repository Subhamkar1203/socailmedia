package com.socialmedia.service.impl;

import com.socialmedia.dto.CommentRequestDTO;
import com.socialmedia.dto.CommentResponseDTO;
import com.socialmedia.entity.Comments;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.exception.PostsNotFound;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.exception.UserNotFoundException;
import com.socialmedia.repository.CommentRepository;
import com.socialmedia.repository.PostsRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.CommentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostsRepository postsRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public CommentResponseDTO addComment(CommentRequestDTO requestDTO) {

        Posts post = postsRepository.findById(requestDTO.getPostId())
                .orElseThrow(() -> new PostsNotFound("Post not found with id "+requestDTO.getPostId()));

        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new UserNotFoundException(requestDTO.getUserId()));


        Integer maxId = commentRepository.findMaxCommentId();
        Integer newId = (maxId == null) ? 1001 : maxId + 1;

        Comments comment = new Comments();
        comment.setCommentId(newId);
        comment.setPost(post);
        comment.setUser(user);
        comment.setCommentText(requestDTO.getCommentText());
        comment.setTimestamp(LocalDateTime.now());

        Comments saved = commentRepository.save(comment);

        return toDTO(saved);
    }


    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getCommentsByPost(Integer postId) {

        return commentRepository.findByPostIdWithUser(postId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }


    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getAllComments() {

        return commentRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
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