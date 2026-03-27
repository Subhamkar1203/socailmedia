package com.socialmedia.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PostsResponseDTO {
    private Integer postId;
    private Integer userId;
    private String username;
    private String content;
    private LocalDateTime timestamp;
}