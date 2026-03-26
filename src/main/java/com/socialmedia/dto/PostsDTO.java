package com.socialmedia.dto;

import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostsDTO {
    private Integer userID;
    private String content;
}
