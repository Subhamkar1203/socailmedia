package com.socialmedia.service;

import com.socialmedia.dto.PostsRequestDTO;
import com.socialmedia.dto.PostsResponseDTO;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.exception.ResourceNotFoundException;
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
public class PostsServiceImpl implements PostsService {

    private final PostsRepository postsRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public PostsResponseDTO savePost(PostsRequestDTO requestDTO) {
        log.info("Saving post for userId={}", requestDTO.getUserId());
        User user = userRepository.findById(requestDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + requestDTO.getUserId()));
        Posts saved = postsRepository.save(
                Posts.builder()
                        .user(user)
                        .content(requestDTO.getContent())
                        .timestamp(LocalDateTime.now())
                        .build());
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PostsResponseDTO getPostById(Integer postId) {
        return toDTO(postsRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Post not found with id: " + postId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostsResponseDTO> getPostsByUser(Integer userId) {
        return postsRepository.findByUser_UserID(userId)
                .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostsResponseDTO> getAllPosts() {
        return postsRepository.findAll()
                .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public void deletePost(Integer postId) {
        if (!postsRepository.existsById(postId))
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        postsRepository.deleteById(postId);
        log.info("Deleted postId={}", postId);
    }

    private PostsResponseDTO toDTO(Posts p) {
        return PostsResponseDTO.builder()
                .postId(p.getPostId())
                .userId(p.getUser().getUserID())
                .username(p.getUser().getUsername())
                .content(p.getContent())
                .timestamp(p.getTimestamp())
                .build();
    }
}