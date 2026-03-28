package com.socialmedia.service.impl;

import com.socialmedia.dto.CommentRequestDTO;
import com.socialmedia.dto.CommentResponseDTO;
import com.socialmedia.entity.Comments;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.exception.ResourceNotFoundException;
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

    // ✅ ADD COMMENT
    @Override
    @Transactional
    public CommentResponseDTO addComment(CommentRequestDTO requestDTO) {

        Posts post = postsRepository.findById(requestDTO.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // ✅ SAFE ID GENERATION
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

    // ✅ COMMENTS BY POST
    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getCommentsByPost(Integer postId) {

        return commentRepository.findByPostIdWithUser(postId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList()); // ✅ NOT .toList()
    }

    // ✅ GET ALL COMMENTS
    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDTO> getAllComments() {

        return commentRepository.findAll()
                .stream()
                .map(this::toDTO)   // ✅ reuse method
                .collect(Collectors.toList());
    }

    // ✅ COMMON MAPPER (single source of truth)
    private CommentResponseDTO toDTO(Comments c) {

        return CommentResponseDTO.builder()
                .commentId(c.getCommentId())
                .postId(c.getPost().getPostID())
                .userId(c.getUser().getUserID())
                .username(c.getUser().getUsername())

                // 🔥 KEEP NAMING CONSISTENT
                .commentText(c.getCommentText())
                .timestamp(c.getTimestamp())

                .build();
    }
}