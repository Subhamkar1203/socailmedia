package com.socialmedia.dto;

import com.socialmedia.entity.Like;

import java.util.List;

/**
 * Aggregates all data required to render the likes dashboard page.
 */
public class LikeDashboardDTO {

    private long totalLikes;
    private long totalPostsLiked;
    private long totalUsersWhoLiked;
    private Integer mostLikedPostId;
    private long mostLikedPostCount;
    private List<UserLikeSummaryDTO> userLikeSummaries;
    private List<PostLikeSummaryDTO> postLikeSummaries;
    private List<Like> allLikes;

    public LikeDashboardDTO() {
    }

    public LikeDashboardDTO(long totalLikes, long totalPostsLiked, long totalUsersWhoLiked,
                            Integer mostLikedPostId, long mostLikedPostCount,
                            List<UserLikeSummaryDTO> userLikeSummaries,
                            List<PostLikeSummaryDTO> postLikeSummaries,
                            List<Like> allLikes) {
        this.totalLikes = totalLikes;
        this.totalPostsLiked = totalPostsLiked;
        this.totalUsersWhoLiked = totalUsersWhoLiked;
        this.mostLikedPostId = mostLikedPostId;
        this.mostLikedPostCount = mostLikedPostCount;
        this.userLikeSummaries = userLikeSummaries;
        this.postLikeSummaries = postLikeSummaries;
        this.allLikes = allLikes;
    }

    /**
     * Returns total likes.
     *
     * @return total likes
     */
    public long getTotalLikes() {
        return totalLikes;
    }

    /**
     * Updates total likes.
     *
     * @param totalLikes total likes
     */
    public void setTotalLikes(long totalLikes) {
        this.totalLikes = totalLikes;
    }

    /**
     * Returns total distinct posts liked.
     *
     * @return total posts liked
     */
    public long getTotalPostsLiked() {
        return totalPostsLiked;
    }

    /**
     * Updates total distinct posts liked.
     *
     * @param totalPostsLiked total posts liked
     */
    public void setTotalPostsLiked(long totalPostsLiked) {
        this.totalPostsLiked = totalPostsLiked;
    }

    /**
     * Returns total distinct users who liked posts.
     *
     * @return total users who liked
     */
    public long getTotalUsersWhoLiked() {
        return totalUsersWhoLiked;
    }

    /**
     * Updates total distinct users who liked posts.
     *
     * @param totalUsersWhoLiked total users who liked
     */
    public void setTotalUsersWhoLiked(long totalUsersWhoLiked) {
        this.totalUsersWhoLiked = totalUsersWhoLiked;
    }

    /**
     * Returns the most liked post ID.
     *
     * @return post ID or null
     */
    public Integer getMostLikedPostId() {
        return mostLikedPostId;
    }

    /**
     * Updates the most liked post ID.
     *
     * @param mostLikedPostId post ID or null
     */
    public void setMostLikedPostId(Integer mostLikedPostId) {
        this.mostLikedPostId = mostLikedPostId;
    }

    /**
     * Returns the like count for the most liked post.
     *
     * @return like count
     */
    public long getMostLikedPostCount() {
        return mostLikedPostCount;
    }

    /**
     * Updates the like count for the most liked post.
     *
     * @param mostLikedPostCount like count
     */
    public void setMostLikedPostCount(long mostLikedPostCount) {
        this.mostLikedPostCount = mostLikedPostCount;
    }

    /**
     * Returns user-wise like summaries.
     *
     * @return user summaries
     */
    public List<UserLikeSummaryDTO> getUserLikeSummaries() {
        return userLikeSummaries;
    }

    /**
     * Updates user-wise like summaries.
     *
     * @param userLikeSummaries user summaries
     */
    public void setUserLikeSummaries(List<UserLikeSummaryDTO> userLikeSummaries) {
        this.userLikeSummaries = userLikeSummaries;
    }

    /**
     * Returns post-wise like summaries.
     *
     * @return post summaries
     */
    public List<PostLikeSummaryDTO> getPostLikeSummaries() {
        return postLikeSummaries;
    }

    /**
     * Updates post-wise like summaries.
     *
     * @param postLikeSummaries post summaries
     */
    public void setPostLikeSummaries(List<PostLikeSummaryDTO> postLikeSummaries) {
        this.postLikeSummaries = postLikeSummaries;
    }

    /**
     * Returns all like rows sorted newest first.
     *
     * @return all likes
     */
    public List<Like> getAllLikes() {
        return allLikes;
    }

    /**
     * Updates all like rows.
     *
     * @param allLikes like rows
     */
    public void setAllLikes(List<Like> allLikes) {
        this.allLikes = allLikes;
    }
}
