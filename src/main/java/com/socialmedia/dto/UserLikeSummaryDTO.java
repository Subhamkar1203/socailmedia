package com.socialmedia.dto;

import java.time.LocalDateTime;

public class UserLikeSummaryDTO {

    private Integer userId;
    private long totalPostsLiked;
    private String postIdsLiked;
    private LocalDateTime lastLikedAt;

    public UserLikeSummaryDTO() {
    }

    public UserLikeSummaryDTO(Integer userId, long totalPostsLiked, String postIdsLiked, LocalDateTime lastLikedAt) {
        this.userId = userId;
        this.totalPostsLiked = totalPostsLiked;
        this.postIdsLiked = postIdsLiked;
        this.lastLikedAt = lastLikedAt;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public long getTotalPostsLiked() {
        return totalPostsLiked;
    }

    public void setTotalPostsLiked(long totalPostsLiked) {
        this.totalPostsLiked = totalPostsLiked;
    }

    public String getPostIdsLiked() {
        return postIdsLiked;
    }

    public void setPostIdsLiked(String postIdsLiked) {
        this.postIdsLiked = postIdsLiked;
    }

    public LocalDateTime getLastLikedAt() {
        return lastLikedAt;
    }

    public void setLastLikedAt(LocalDateTime lastLikedAt) {
        this.lastLikedAt = lastLikedAt;
    }
}
