package com.socialmedia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentRequestDTO {

    @NotNull(message = "postId is required")
    private Integer postId;

    @NotNull(message = "userId is required")
    private Integer userId;

    @NotBlank(message = "commentText cannot be empty")
    private String commentText;
}