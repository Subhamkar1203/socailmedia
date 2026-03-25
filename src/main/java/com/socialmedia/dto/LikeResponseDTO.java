package com.socialmedia.dto;

import java.time.LocalDateTime;

public class LikeResponseDTO {

    private Integer likeId;
    private Integer userId;
    private Integer postId;
    private LocalDateTime createdAt;
    private boolean liked;
    private long likeCount;
    private String message;

    public LikeResponseDTO() {
    }

    public LikeResponseDTO(Integer likeId, Integer userId, Integer postId,
                           LocalDateTime createdAt, boolean liked,
                           long likeCount, String message) {
        this.likeId = likeId;
        this.userId = userId;
        this.postId = postId;
        this.createdAt = createdAt;
        this.liked = liked;
        this.likeCount = likeCount;
        this.message = message;
    }

    public Integer getLikeId() {
        return likeId;
    }

    public void setLikeId(Integer likeId) {
        this.likeId = likeId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isLiked() {
        return liked;
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
    }

    public long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(long likeCount) {
        this.likeCount = likeCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
