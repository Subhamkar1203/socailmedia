package com.socialmedia.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class LikeResponseDTO {

    private Integer likeId;
    private Integer userId;
    private String username;
    private Integer postId;
    private LocalDateTime createdAt;
    private boolean liked;
    private long likeCount;
    private String message;
}