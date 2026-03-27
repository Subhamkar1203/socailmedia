package com.socialmedia.controller;

import com.socialmedia.dto.CommentRequestDTO;
import com.socialmedia.dto.CommentResponseDTO;
import com.socialmedia.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Tag(name = "Comments API")
public class CommentsApiController {

    private final CommentService commentService;

    @Operation(summary = "Add a comment")
    @PostMapping
    public ResponseEntity<CommentResponseDTO> add(@Valid @RequestBody CommentRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(dto));
    }

    @Operation(summary = "Get comments for a post")
    @GetMapping("/{postId}")
    public ResponseEntity<List<CommentResponseDTO>> getByPost(@PathVariable Integer postId) {
        return ResponseEntity.ok(commentService.getCommentsByPost(postId));
    }
}