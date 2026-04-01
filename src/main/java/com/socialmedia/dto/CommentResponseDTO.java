package com.socialmedia.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponseDTO {
    private Integer commentId;
    private Integer postId;
    private Integer userId;
    private String username;
    private String commentText;
    private LocalDateTime timestamp;
}