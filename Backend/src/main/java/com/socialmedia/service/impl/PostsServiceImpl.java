package com.socialmedia.service.impl;

import com.socialmedia.dto.PostsDTO;
import com.socialmedia.dto.PostsResponseDTO;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.exception.PostsNotFound;
import com.socialmedia.exception.UserNotFoundException;
import com.socialmedia.repository.PostsRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.PostsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostsServiceImpl implements PostsService {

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
                .orElseThrow(() -> new UserNotFoundException(postDTO.getUserID()));

        Integer maxId = postsRepository.findMaxPostId();
        Integer nextId = (maxId == null) ? 101 : maxId + 1;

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
                .orElseThrow(() -> new PostsNotFound("Post not found with postID "+postID));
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
                .orElseThrow(() -> new PostsNotFound("Post not found with ID "+postID));
        postsRepository.delete(post);
        return String.format("Post %d deleted successfully", postID);
    }
}