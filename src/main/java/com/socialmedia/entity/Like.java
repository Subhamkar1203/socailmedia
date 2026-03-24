package com.socialmedia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Persists a like action against either a post or a comment.
 */
@Entity
@Table(name = "likes")
public class Like {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "post_id")
    private Long postId;

    @Column(name = "comment_id")
    private Long commentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "like_type", nullable = false)
    private LikeType likeType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Like() {
    }

    public Like(Long id, Long userId, Long postId, Long commentId, LikeType likeType, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.postId = postId;
        this.commentId = commentId;
        this.likeType = likeType;
        this.createdAt = createdAt;
    }

    public Like(Long userId, Long postId, Long commentId, LikeType likeType) {
        this.userId = userId;
        this.postId = postId;
        this.commentId = commentId;
        this.likeType = likeType;
    }

    /**
     * Sets the creation timestamp when the entity is first persisted.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Returns the like identifier.
     *
     * @return persisted ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Updates the like identifier.
     *
     * @param id persisted ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the user who performed the like action.
     *
     * @return user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Updates the user who performed the like action.
     *
     * @param userId user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Returns the liked post ID when the target is a post.
     *
     * @return post ID or null
     */
    public Long getPostId() {
        return postId;
    }

    /**
     * Updates the liked post ID.
     *
     * @param postId post ID or null
     */
    public void setPostId(Long postId) {
        this.postId = postId;
    }

    /**
     * Returns the liked comment ID when the target is a comment.
     *
     * @return comment ID or null
     */
    public Long getCommentId() {
        return commentId;
    }

    /**
     * Updates the liked comment ID.
     *
     * @param commentId comment ID or null
     */
    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    /**
     * Returns the target type of the like.
     *
     * @return like target type
     */
    public LikeType getLikeType() {
        return likeType;
    }

    /**
     * Updates the target type of the like.
     *
     * @param likeType like target type
     */
    public void setLikeType(LikeType likeType) {
        this.likeType = likeType;
    }

    /**
     * Returns the timestamp when the like was created.
     *
     * @return creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Updates the creation timestamp.
     *
     * @param createdAt creation time
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
