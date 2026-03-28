package com.socialmedia.controller;

import com.socialmedia.dto.CommentRequestDTO;
import com.socialmedia.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentsViewController {

    private final CommentService commentService;

    // Handle add comment form submission, redirect back to post
    @PostMapping("/add")
    public String addComment(@Valid @ModelAttribute CommentRequestDTO dto,
                             BindingResult result) {
        if (result.hasErrors()) {
            return "redirect:/posts/" + dto.getPostId();
        }
        commentService.addComment(dto);
        return "redirect:/posts/" + dto.getPostId();
    }
}