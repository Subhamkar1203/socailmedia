package com.socialmedia.controller;

import java.util.List;

import com.socialmedia.dto.PostsDTO;
import com.socialmedia.entity.Posts;
import com.socialmedia.service.PostsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@RestController
@RequestMapping("/post")
public class PostsController {
    @Autowired
    PostsServiceImpl obj;
    @PostMapping("/savePost")
    public String savePost(@RequestBody PostsDTO postDTO) {
        return obj.savePost(postDTO);
    }

    @GetMapping("postId/{postId}")
    public Object getPost(@PathVariable Integer postId)
    {
        try {
            Posts post = obj.getParticular(postId);
            return post;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
    @GetMapping("userId/{userId}")
    public List<Posts> getPostsByUser(@PathVariable Integer userId, Model model) {

        List<Posts> posts = obj.getAll(userId);

        return posts;
    }
    @GetMapping("/all")
    public List<Posts> getAllPosts(Model model) {
        List<Posts> posts = obj.getAllPosts();
        return posts;
    }
    //using params to delete
    @PutMapping("/del")
    public String deleteParticularPost(@RequestParam Integer postID)
    {
        try {
            obj.deleteParticular(postID);
            return "Post deleted successfully";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

}

