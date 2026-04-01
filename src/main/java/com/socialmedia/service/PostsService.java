package com.socialmedia.service;

import com.socialmedia.dto.PostsDTO;
import com.socialmedia.dto.PostsResponseDTO;

import java.util.List;

public interface PostsService {
    String savePost(PostsDTO postDTO);
    PostsResponseDTO getParticular(Integer postID);
    List<PostsResponseDTO> getAll(Integer userID);
    List<PostsResponseDTO> getAllPosts();
    String deleteParticular(Integer postID);
}