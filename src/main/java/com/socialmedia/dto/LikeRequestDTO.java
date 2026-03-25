package com.socialmedia.dto;

public class LikeRequestDTO {

    private Integer userId;
    private Integer postId;

    public LikeRequestDTO() {
    }

    public LikeRequestDTO(Integer userId, Integer postId) {
        this.userId = userId;
        this.postId = postId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getPostId() {
        return postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }
}
