package com.socialmedia.controller;

import com.socialmedia.dto.PostsRequestDTO;
import com.socialmedia.dto.PostsResponseDTO;
import com.socialmedia.service.PostsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
@Tag(name = "Posts", description = "Post management endpoints")
public class PostsApiController {

    private final PostsService postsService;

    @Operation(summary = "Create a new post")
    @PostMapping
    public ResponseEntity<PostsResponseDTO> createPost(@Valid @RequestBody PostsRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postsService.savePost(requestDTO));
    }

    @Operation(summary = "Get a post by ID")
    @GetMapping("/{postId}")
    public ResponseEntity<PostsResponseDTO> getPost(@PathVariable Integer postId) {
        return ResponseEntity.ok(postsService.getPostById(postId));
    }

    @Operation(summary = "Get all posts by a user")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostsResponseDTO>> getPostsByUser(@PathVariable Integer userId) {
        return ResponseEntity.ok(postsService.getPostsByUser(userId));
    }

    @Operation(summary = "Get all posts")
    @GetMapping
    public ResponseEntity<List<PostsResponseDTO>> getAllPosts() {
        return ResponseEntity.ok(postsService.getAllPosts());
    }

    @Operation(summary = "Delete a post by ID")
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Integer postId) {
        postsService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }
}