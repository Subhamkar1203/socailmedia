package com.socialmedia.dto;

import com.socialmedia.entity.LikeType;

/**
 * Carries like toggle input from the web layer into the service layer.
 */
public class LikeRequestDTO {

    private Long userId;
    private Long postId;
    private Long commentId;
    private LikeType likeType;

    public LikeRequestDTO() {
    }

    public LikeRequestDTO(Long userId, Long postId, Long commentId, LikeType likeType) {
        this.userId = userId;
        this.postId = postId;
        this.commentId = commentId;
        this.likeType = likeType;
    }

    /**
     * Returns the acting user ID.
     *
     * @return user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Updates the acting user ID.
     *
     * @param userId user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Returns the target post ID.
     *
     * @return post ID or null
     */
    public Long getPostId() {
        return postId;
    }

    /**
     * Updates the target post ID.
     *
     * @param postId post ID or null
     */
    public void setPostId(Long postId) {
        this.postId = postId;
    }

    /**
     * Returns the target comment ID.
     *
     * @return comment ID or null
     */
    public Long getCommentId() {
        return commentId;
    }

    /**
     * Updates the target comment ID.
     *
     * @param commentId comment ID or null
     */
    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    /**
     * Returns the like target type.
     *
     * @return like type
     */
    public LikeType getLikeType() {
        return likeType;
    }

    /**
     * Updates the like target type.
     *
     * @param likeType like type
     */
    public void setLikeType(LikeType likeType) {
        this.likeType = likeType;
    }
}
