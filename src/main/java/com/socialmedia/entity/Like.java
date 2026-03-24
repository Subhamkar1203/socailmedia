package com.socialmedia.entity;

/*
  CREATE TABLE likes (
      likeID    INT AUTO_INCREMENT PRIMARY KEY,
      userID    INT NOT NULL,
      postID    INT NOT NULL,
      timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
  );
*/

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Simple JPA entity mapping to the likes table.
 */
@Entity
@Table(name = "likes")
public class Like {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "likeID")
    private Integer likeId;

    @Column(name = "userID", nullable = false)
    private Integer userId;

    @Column(name = "postID", nullable = false)
    private Integer postId;

    @Column(name = "timestamp", updatable = false, insertable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    /**
     * Creates an empty Like object.
     */
    public Like() {
    }

    /**
     * Creates a Like object with all fields.
     *
     * @param likeId like ID
     * @param userId user ID
     * @param postId post ID
     * @param createdAt creation time
     */
    public Like(Integer likeId, Integer userId, Integer postId, LocalDateTime createdAt) {
        this.likeId = likeId;
        this.userId = userId;
        this.postId = postId;
        this.createdAt = createdAt;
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
}
