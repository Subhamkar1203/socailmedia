package com.socialmedia.dto;

import java.time.LocalDateTime;

/**
 * Summarizes likes grouped by user.
 */
public class UserLikeSummaryDTO {

    private Integer userId;
    private long totalPostsLiked;
    private String postIdsLiked;
    private LocalDateTime lastLikedAt;

    public UserLikeSummaryDTO(Integer userId, long totalPostsLiked, String postIdsLiked, LocalDateTime lastLikedAt) {
        this.userId = userId;
        this.totalPostsLiked = totalPostsLiked;
        this.postIdsLiked = postIdsLiked;
        this.lastLikedAt = lastLikedAt;
    }

    /**
     * Returns the user ID.
     *
     * @return user ID
     */
    public Integer getUserId() {
        return userId;
    }

    /**
     * Updates the user ID.
     *
     * @param userId user ID
     */
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    /**
     * Returns the number of posts liked by the user.
     *
     * @return total posts liked
     */
    public long getTotalPostsLiked() {
        return totalPostsLiked;
    }

    /**
     * Updates the number of posts liked by the user.
     *
     * @param totalPostsLiked total liked posts
     */
    public void setTotalPostsLiked(long totalPostsLiked) {
        this.totalPostsLiked = totalPostsLiked;
    }

    /**
     * Returns the comma-separated post IDs liked by the user.
     *
     * @return post ID list
     */
    public String getPostIdsLiked() {
        return postIdsLiked;
    }

    /**
     * Updates the comma-separated post IDs liked by the user.
     *
     * @param postIdsLiked post ID list
     */
    public void setPostIdsLiked(String postIdsLiked) {
        this.postIdsLiked = postIdsLiked;
    }

    /**
     * Returns the most recent like time for the user.
     *
     * @return last liked timestamp
     */
    public LocalDateTime getLastLikedAt() {
        return lastLikedAt;
    }

    /**
     * Updates the most recent like time for the user.
     *
     * @param lastLikedAt last liked timestamp
     */
    public void setLastLikedAt(LocalDateTime lastLikedAt) {
        this.lastLikedAt = lastLikedAt;
    }
}
