package com.socialmedia.service;

import com.socialmedia.dto.LikeRequestDTO;
import com.socialmedia.dto.LikeResponseDTO;

import java.util.List;

/**
 * Defines the business contract for like actions and read operations.
 */
public interface LikeService {

    /**
     * Toggles a like on a post for a user.
     *
     * @param request like toggle request
     * @return resulting like state and counts
     */
    LikeResponseDTO togglePostLike(LikeRequestDTO request);

    /**
     * Toggles a like on a comment for a user.
     *
     * @param request like toggle request
     * @return resulting like state and counts
     */
    LikeResponseDTO toggleCommentLike(LikeRequestDTO request);

    /**
     * Returns the total like count for a post.
     *
     * @param postId post ID
     * @return like count
     */
    long getPostLikeCount(Long postId);

    /**
     * Returns the total like count for a comment.
     *
     * @param commentId comment ID
     * @return like count
     */
    long getCommentLikeCount(Long commentId);

    /**
     * Returns user IDs that currently like a post.
     *
     * @param postId post ID
     * @return user IDs
     */
    List<Long> getUserIdsByPostLike(Long postId);

    /**
     * Checks whether a user has liked a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return true when liked
     */
    boolean hasUserLikedPost(Long userId, Long postId);
}
