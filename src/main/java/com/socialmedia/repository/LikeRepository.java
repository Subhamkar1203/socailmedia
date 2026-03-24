package com.socialmedia.repository;

import com.socialmedia.entity.Like;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for the Like entity.
 */
public interface LikeRepository extends JpaRepository<Like, Integer> {

    /**
     * Checks if a like already exists for a user and post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return true if the like exists
     */
    boolean existsByUserIdAndPostId(Integer userId, Integer postId);

    /**
     * Finds one like by user and post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return matching like if found
     */
    Optional<Like> findByUserIdAndPostId(Integer userId, Integer postId);

    /**
     * Counts how many likes a post has.
     *
     * @param postId post ID
     * @return total like count
     */
    long countByPostId(Integer postId);

    /**
     * Gets all likes for one post.
     *
     * @param postId post ID
     * @return likes for that post
     */
    List<Like> findByPostId(Integer postId);

    /**
     * Gets all likes made by one user.
     *
     * @param userId user ID
     * @return likes by that user
     */
    List<Like> findByUserId(Integer userId);

    /**
     * Finds likes created between two timestamps.
     *
     * @param from start timestamp
     * @param to end timestamp
     * @return likes in range
     */
    List<Like> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);

    /**
     * Deletes a like by user and post.
     *
     * @param userId user ID
     * @param postId post ID
     */
    @Modifying
    @Transactional
    void deleteByUserIdAndPostId(Integer userId, Integer postId);
}
