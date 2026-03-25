package com.socialmedia.dto;

import java.time.LocalDateTime;

public class PostLikeSummaryDTO {

    private Integer postId;
    private long totalLikes;
    private String likedByUserIds;
    private LocalDateTime firstLikedAt;

    public PostLikeSummaryDTO() {
    }

    public PostLikeSummaryDTO(Integer postId, long totalLikes, String likedByUserIds, LocalDateTime firstLikedAt) {
        this.postId = postId;
        this.totalLikes = totalLikes;
        this.likedByUserIds = likedByUserIds;
        this.firstLikedAt = firstLikedAt;
    }

    public Integer getPostId() {
        return postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public long getTotalLikes() {
        return totalLikes;
    }

    public void setTotalLikes(long totalLikes) {
        this.totalLikes = totalLikes;
    }

    public String getLikedByUserIds() {
        return likedByUserIds;
    }

    public void setLikedByUserIds(String likedByUserIds) {
        this.likedByUserIds = likedByUserIds;
    }

    public LocalDateTime getFirstLikedAt() {
        return firstLikedAt;
    }

    public void setFirstLikedAt(LocalDateTime firstLikedAt) {
        this.firstLikedAt = firstLikedAt;
    }
}
