package com.socialmedia.dto;

import java.time.LocalDateTime;

/**
 * This is what we send back to the frontend.
 */
public class LikeResponseDTO {

    private Integer likeId;
    private Integer userId;
    private Integer postId;
    private LocalDateTime createdAt;
    private boolean liked;
    private long likeCount;
    private String message;

    /**
     * Creates an empty response object.
     */
    public LikeResponseDTO() {
    }

    /**
     * Creates a response object with all fields.
     *
     * @param likeId like ID
     * @param userId user ID
     * @param postId post ID
     * @param createdAt creation time
     * @param liked current like state
     * @param likeCount total likes on the post
     * @param message response message
     */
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

    /**
     * Returns the like ID.
     *
     * @return like ID
     */
    public Integer getLikeId() {
        return likeId;
    }

    /**
     * Sets the like ID.
     *
     * @param likeId like ID
     */
    public void setLikeId(Integer likeId) {
        this.likeId = likeId;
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
     * Sets the user ID.
     *
     * @param userId user ID
     */
    public void setUserId(Integer userId) {
        this.userId = userId;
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
     * Sets the post ID.
     *
     * @param postId post ID
     */
    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    /**
     * Returns when the like was created.
     *
     * @return created time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets when the like was created.
     *
     * @param createdAt created time
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns whether the post is liked.
     *
     * @return true if liked
     */
    public boolean isLiked() {
        return liked;
    }

    /**
     * Sets whether the post is liked.
     *
     * @param liked true if liked
     */
    public void setLiked(boolean liked) {
        this.liked = liked;
    }

    /**
     * Returns the total number of likes on a post.
     *
     * @return like count
     */
    public long getLikeCount() {
        return likeCount;
    }

    /**
     * Sets the total number of likes on a post.
     *
     * @param likeCount like count
     */
    public void setLikeCount(long likeCount) {
        this.likeCount = likeCount;
    }

    /**
     * Returns the response message.
     *
     * @return message text
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the response message.
     *
     * @param message message text
     */
    public void setMessage(String message) {
        this.message = message;
    }
}
