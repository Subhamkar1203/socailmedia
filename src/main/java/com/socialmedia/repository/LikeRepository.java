package com.socialmedia.repository;

import com.socialmedia.entity.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Provides persistence access for like records.
 */
public interface LikeRepository extends JpaRepository<Like, Long> {

    /**
     * Finds a user's like on a specific post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return matching like, if present
     */
    Optional<Like> findByUserIdAndPostId(Long userId, Long postId);

    /**
     * Finds a user's like on a specific comment.
     *
     * @param userId user ID
     * @param commentId comment ID
     * @return matching like, if present
     */
    Optional<Like> findByUserIdAndCommentId(Long userId, Long commentId);

    /**
     * Counts total likes for a post.
     *
     * @param postId post ID
     * @return aggregate like count
     */
    long countByPostId(Long postId);

    /**
     * Counts total likes for a comment.
     *
     * @param commentId comment ID
     * @return aggregate like count
     */
    long countByCommentId(Long commentId);

    /**
     * Returns all likes for a given post.
     *
     * @param postId post ID
     * @return likes for the post
     */
    List<Like> findAllByPostId(Long postId);

    /**
     * Checks whether a user has liked a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return true when a matching like exists
     */
    boolean existsByUserIdAndPostId(Long userId, Long postId);

    /**
     * Deletes a user's like on a post.
     *
     * @param userId user ID
     * @param postId post ID
     */
    void deleteByUserIdAndPostId(Long userId, Long postId);

    /**
     * Deletes a user's like on a comment.
     *
     * @param userId user ID
     * @param commentId comment ID
     */
    void deleteByUserIdAndCommentId(Long userId, Long commentId);
}
