package com.socialmedia.controller;

import com.socialmedia.dto.PostsDTO;
import com.socialmedia.dto.PostsResponseDTO;
import com.socialmedia.service.PostsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostsController {

    @Autowired
    private PostsService postsService;

    @PostMapping
    public ResponseEntity<String> savePost(@RequestBody PostsDTO postDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postsService.savePost(postDTO));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostsResponseDTO> getPost(@PathVariable Integer postId) {
            return ResponseEntity.ok(postsService.getParticular(postId));

    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostsResponseDTO>> getPostsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(postsService.getAll(userId));
    }

    @GetMapping
    public ResponseEntity<List<PostsResponseDTO>> getAllPosts() {
        return ResponseEntity.ok(postsService.getAllPosts());
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<String> deletePost(@PathVariable Integer postId) {
            return ResponseEntity.ok(postsService.deleteParticular(postId));

    }
}