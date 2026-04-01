package com.socialmedia.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PostsResponseDTO {
    private Integer postID;
    private String content;
    private LocalDateTime timestamp;
    private Integer userID;
    private String username;
}