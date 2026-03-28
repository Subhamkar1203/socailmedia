package com.socialmedia.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FeedItemDTO {

    private Integer userId;
    private String username;

    private Integer postId;
    private String content;

    private LocalDateTime createdAt;

   
    private int likeCount;
    private boolean isLiked;

    private int commentCount;
    private List<CommentDTO> comments;
}