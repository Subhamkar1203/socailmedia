package com.socialmedia.dto;

import java.time.LocalDateTime;

/**
 * Summarizes likes grouped by post.
 */
public class PostLikeSummaryDTO {

    private Integer postId;
    private long totalLikes;
    private String likedByUserIds;
    private LocalDateTime firstLikedAt;

    public PostLikeSummaryDTO(Integer postId, long totalLikes, String likedByUserIds, LocalDateTime firstLikedAt) {
        this.postId = postId;
        this.totalLikes = totalLikes;
        this.likedByUserIds = likedByUserIds;
        this.firstLikedAt = firstLikedAt;
    }

    /**
     * Returns the post ID.
     *
     * @return post ID
     */
    public Integer getPostId() {
        return postId;
    }

    /**
     * Updates the post ID.
     *
     * @param postId post ID
     */
    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    /**
     * Returns the total likes on the post.
     *
     * @return total likes
     */
    public long getTotalLikes() {
        return totalLikes;
    }

    /**
     * Updates the total likes on the post.
     *
     * @param totalLikes total likes
     */
    public void setTotalLikes(long totalLikes) {
        this.totalLikes = totalLikes;
    }

    /**
     * Returns the comma-separated user IDs who liked the post.
     *
     * @return user ID list
     */
    public String getLikedByUserIds() {
        return likedByUserIds;
    }

    /**
     * Updates the comma-separated user IDs who liked the post.
     *
     * @param likedByUserIds user ID list
     */
    public void setLikedByUserIds(String likedByUserIds) {
        this.likedByUserIds = likedByUserIds;
    }

    /**
     * Returns the first like timestamp for the post.
     *
     * @return first liked timestamp
     */
    public LocalDateTime getFirstLikedAt() {
        return firstLikedAt;
    }

    /**
     * Updates the first like timestamp for the post.
     *
     * @param firstLikedAt first liked timestamp
     */
    public void setFirstLikedAt(LocalDateTime firstLikedAt) {
        this.firstLikedAt = firstLikedAt;
    }
}
