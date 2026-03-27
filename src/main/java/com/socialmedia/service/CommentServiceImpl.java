package com.socialmedia.service;

import com.socialmedia.dto.CommentRequestDTO;
import com.socialmedia.dto.CommentResponseDTO;
import com.socialmedia.entity.Comments;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.repository.CommentRepository;
import com.socialmedia.repository.PostsRepository;
import com.socialmedia.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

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
        log.info("Adding comment by userId={} on postId={}", requestDTO.getUserId(), requestDTO.getPostId());
        Posts post = postsRepository.findById(requestDTO.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Post not found with id: " + requestDTO.getPostId()));
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + requestDTO.getUserId()));
        Comments comment = new Comments();
        comment.setPost(post);
        comment.setUser(user);
        comment.setCommentText(requestDTO.getCommentText());
        comment.setTimestamp(LocalDateTime.now());
        return toDTO(commentRepository.save(comment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getCommentsByPost(Integer postId) {
        return commentRepository.findByPost_PostId(postId)
                .stream().map(this::toDTO).toList();
    }

    private CommentResponseDTO toDTO(Comments c) {
        return CommentResponseDTO.builder()
                .commentId(c.getCommentId())
                .postId(c.getPost().getPostId())
                .userId(c.getUser().getUserID())
                .username(c.getUser().getUsername())
                .commentText(c.getCommentText())
                .timestamp(c.getTimestamp())
                .build();
    }
}