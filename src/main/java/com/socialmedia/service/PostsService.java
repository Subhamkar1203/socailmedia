package com.socialmedia.service;

import com.socialmedia.dto.PostsDTO;
import com.socialmedia.entity.Posts;

import java.util.List;

public interface PostsService {
    String savePost(PostsDTO postdto);
    List<Posts> getAll(Integer userID);
    Posts getParticular(Integer postID);
    List<Posts> getAllPosts();
    String deleteParticular(Integer postID);
}

