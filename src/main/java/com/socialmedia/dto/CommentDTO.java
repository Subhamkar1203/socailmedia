package com.socialmedia.dto;

import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import lombok.Data;

import java.time.LocalTime;
@Data
public class CommentDTO {
    private int commentID;
    private Posts postID;
    private User userID;
    private String Comment_text;
    private LocalTime timestamp;
}

