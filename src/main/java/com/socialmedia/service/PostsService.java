package com.socialmedia.service;

import com.socialmedia.dto.PostsRequestDTO;
import com.socialmedia.dto.PostsResponseDTO;
import java.util.List;

public interface PostsService {
    PostsResponseDTO savePost(PostsRequestDTO requestDTO);
    PostsResponseDTO getPostById(Integer postId);
    List<PostsResponseDTO> getPostsByUser(Integer userId);
    List<PostsResponseDTO> getAllPosts();
    void deletePost(Integer postId);
}