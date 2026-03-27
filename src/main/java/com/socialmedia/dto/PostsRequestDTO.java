package com.socialmedia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostsRequestDTO {

    @NotNull(message = "userId is required")
    private Integer userId;

    @NotBlank(message = "content cannot be empty")
    private String content;
}