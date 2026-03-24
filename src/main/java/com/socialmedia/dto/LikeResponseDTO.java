package com.socialmedia.dto;

import com.socialmedia.entity.LikeType;

import java.time.LocalDateTime;

/**
 * Returns like state and summary data back to the web layer.
 */
public class LikeResponseDTO {

    private Long id;
    private Long userId;
    private Long postId;
    private Long commentId;
    private LikeType likeType;
    private LocalDateTime createdAt;
    private boolean liked;
    private long likeCount;

    public LikeResponseDTO() {
    }

    public LikeResponseDTO(Long id, Long userId, Long postId, Long commentId, LikeType likeType,
                           LocalDateTime createdAt, boolean liked, long likeCount) {
        this.id = id;
        this.userId = userId;
        this.postId = postId;
        this.commentId = commentId;
        this.likeType = likeType;
        this.createdAt = createdAt;
        this.liked = liked;
        this.likeCount = likeCount;
    }

    /**
     * Returns the like identifier.
     *
     * @return like ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Updates the like identifier.
     *
     * @param id like ID
     */
    public void setId(Long id) {
        this.id = id;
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
     * Returns the post ID when the target is a post.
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
     * Returns the comment ID when the target is a comment.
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

    /**
     * Returns the creation timestamp for persisted likes.
     *
     * @return creation time or null
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Updates the creation timestamp.
     *
     * @param createdAt creation time or null
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns whether the toggle result is currently liked.
     *
     * @return true when liked, false when unliked
     */
    public boolean isLiked() {
        return liked;
    }

    /**
     * Updates the current like state after toggle.
     *
     * @param liked current like state
     */
    public void setLiked(boolean liked) {
        this.liked = liked;
    }

    /**
     * Returns the current aggregate like count.
     *
     * @return like count
     */
    public long getLikeCount() {
        return likeCount;
    }

    /**
     * Updates the current aggregate like count.
     *
     * @param likeCount like count
     */
    public void setLikeCount(long likeCount) {
        this.likeCount = likeCount;
    }
}
