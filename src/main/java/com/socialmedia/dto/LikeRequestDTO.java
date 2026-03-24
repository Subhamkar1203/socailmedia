package com.socialmedia.dto;

/**
 * This is what the frontend sends when liking a post.
 */
public class LikeRequestDTO {

    private Integer userId;
    private Integer postId;

    /**
     * Creates an empty request object.
     */
    public LikeRequestDTO() {
    }

    /**
     * Creates a request object with both IDs.
     *
     * @param userId user ID
     * @param postId post ID
     */
    public LikeRequestDTO(Integer userId, Integer postId) {
        this.userId = userId;
        this.postId = postId;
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
}
