package com.socialmedia.service;

import com.socialmedia.dto.LikeDashboardDTO;
import com.socialmedia.dto.LikeFilterResultDTO;
import com.socialmedia.dto.LikeRequestDTO;
import com.socialmedia.dto.LikeResponseDTO;
import com.socialmedia.dto.PostLikeSummaryDTO;
import com.socialmedia.dto.UserLikeSummaryDTO;
import com.socialmedia.entity.Like;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for all Like module operations.
 */
public interface LikeService {

    /**
     * Likes a post if it has not already been liked.
     *
     * @param request like request data
     * @return like response
     */
    LikeResponseDTO likePost(LikeRequestDTO request);

    /**
     * Unlikes a post if the like exists.
     *
     * @param userId user ID
     * @param postId post ID
     * @return like response
     */
    LikeResponseDTO unlikePost(Integer userId, Integer postId);

    /**
     * Toggles a like for a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return like response
     */
    LikeResponseDTO toggleLike(Integer userId, Integer postId);

    /**
     * Returns the total like count for a post.
     *
     * @param postId post ID
     * @return like response with count
     */
    LikeResponseDTO getLikeCount(Integer postId);

    /**
     * Checks whether a user has liked a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return like response with status
     */
    LikeResponseDTO checkLike(Integer userId, Integer postId);

    /**
     * Returns all user IDs who liked a post.
     *
     * @param postId post ID
     * @return user IDs
     */
    List<Integer> getUsersWhoLikedPost(Integer postId);

    /**
     * Returns all post IDs liked by a user.
     *
     * @param userId user ID
     * @return post IDs
     */
    List<Integer> getPostsLikedByUser(Integer userId);

    /**
     * Returns all like records.
     *
     * @return all likes
     */
    List<Like> getAllLikes();

    /**
     * Returns one like by ID.
     *
     * @param likeId like ID
     * @return like record
     */
    Like getLikeById(Integer likeId);

    /**
     * Deletes one like by ID.
     *
     * @param likeId like ID
     */
    void deleteLikeById(Integer likeId);

    /**
     * Returns dashboard data for the all-likes page.
     *
     * @return dashboard DTO
     */
    LikeDashboardDTO getDashboardData();

    /**
     * Returns user-wise like summaries for the full dashboard page.
     *
     * @return user summaries
     */
    List<UserLikeSummaryDTO> getUserWiseLikes();

    /**
     * Returns post-wise like summaries for the full dashboard page.
     *
     * @return post summaries
     */
    List<PostLikeSummaryDTO> getPostWiseLikes();

    /**
     * Returns the total number of likes.
     *
     * @return total likes
     */
    long getTotalLikes();

    /**
     * Returns the total number of distinct liked posts.
     *
     * @return distinct post count
     */
    long getTotalPostsLiked();

    /**
     * Returns the total number of distinct users who liked posts.
     *
     * @return distinct user count
     */
    long getTotalUsersWhoLiked();

    /**
     * Returns the post ID with the highest number of likes.
     *
     * @return most liked post ID or null
     */
    Integer getMostLikedPostId();

    /**
     * Filters likes by user ID, post ID, and optional date range.
     *
     * @param userId optional user ID
     * @param postId optional post ID
     * @param dateFrom optional start date
     * @param dateTo optional end date
     * @return filter result DTO
     */
    LikeFilterResultDTO filterLikes(Integer userId, Integer postId, LocalDate dateFrom, LocalDate dateTo);
}
