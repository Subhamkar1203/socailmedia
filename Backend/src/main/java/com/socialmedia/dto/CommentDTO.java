package com.socialmedia.dto;

import lombok.*;

import java.time.LocalDateTime;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommentDTO {

    private Integer commentId;
    private Integer userId;
    private String username;
    private String content;
    private LocalDateTime createdAt;
}