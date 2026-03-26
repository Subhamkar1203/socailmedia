package com.socialmedia.service;

import com.socialmedia.dto.PostsDTO;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.repository.PostsRepository;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PostsServiceImpl implements PostsService {
    @Autowired
    PostsRepository rep;
    @Autowired
    UserRepository userRepository;
    @Override
    public String savePost(PostsDTO postdto) {
        Integer userId = postdto.getUserID();
        User user=userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Posts post=Posts.builder()
                .content(postdto.getContent())
                .build();
        post.setUserID(user);
        post.setTimestamp(LocalDateTime.now());
        rep.save(post);
        return user.getUsername()+"'s post saved successfully";

    }

    @Override
    public List<Posts> getAll(Integer userID) {
        return rep.findByUserID_UserID(userID);
    }

    @Override
    public Posts getParticular(Integer postID) {
        Optional<Posts> post=rep.findById(postID);
        if(post.isPresent())
            return post.get();
        else
        {
            throw new RuntimeException("User not found");
        }
    }

    @Override
    public List<Posts> getAllPosts() {
        return rep.findAll();
    }

    @Override
    public String deleteParticular(Integer postID) {
        Posts post = rep.findById(postID)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        rep.deleteById(postID);
        return postID+" deleted successfully";
    }


}
