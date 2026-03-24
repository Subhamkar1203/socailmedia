package com.socialmedia.dto;

import com.socialmedia.entity.Like;

import java.time.LocalDate;
import java.util.List;

/**
 * Holds filter inputs and filter results for the likes filter page.
 */
public class LikeFilterResultDTO {

    private Integer filteredUserId;
    private Integer filteredPostId;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private List<Like> filteredLikes;
    private long filteredCount;
    private List<Integer> postIdsLikedByUser;
    private List<Integer> userIdsWhoLikedPost;
    private boolean userHasLikedPost;
    private Like specificLike;

    /**
     * Creates an empty filter result object.
     */
    public LikeFilterResultDTO() {
    }

    /**
     * Returns the filtered user ID.
     *
     * @return user ID
     */
    public Integer getFilteredUserId() {
        return filteredUserId;
    }

    /**
     * Sets the filtered user ID.
     *
     * @param filteredUserId user ID
     */
    public void setFilteredUserId(Integer filteredUserId) {
        this.filteredUserId = filteredUserId;
    }

    /**
     * Returns the filtered post ID.
     *
     * @return post ID
     */
    public Integer getFilteredPostId() {
        return filteredPostId;
    }

    /**
     * Sets the filtered post ID.
     *
     * @param filteredPostId post ID
     */
    public void setFilteredPostId(Integer filteredPostId) {
        this.filteredPostId = filteredPostId;
    }

    /**
     * Returns the start date filter.
     *
     * @return from date
     */
    public LocalDate getDateFrom() {
        return dateFrom;
    }

    /**
     * Sets the start date filter.
     *
     * @param dateFrom from date
     */
    public void setDateFrom(LocalDate dateFrom) {
        this.dateFrom = dateFrom;
    }

    /**
     * Returns the end date filter.
     *
     * @return to date
     */
    public LocalDate getDateTo() {
        return dateTo;
    }

    /**
     * Sets the end date filter.
     *
     * @param dateTo to date
     */
    public void setDateTo(LocalDate dateTo) {
        this.dateTo = dateTo;
    }

    /**
     * Returns the filtered likes.
     *
     * @return matching likes
     */
    public List<Like> getFilteredLikes() {
        return filteredLikes;
    }

    /**
     * Sets the filtered likes.
     *
     * @param filteredLikes matching likes
     */
    public void setFilteredLikes(List<Like> filteredLikes) {
        this.filteredLikes = filteredLikes;
    }

    /**
     * Returns the filtered result count.
     *
     * @return result count
     */
    public long getFilteredCount() {
        return filteredCount;
    }

    /**
     * Sets the filtered result count.
     *
     * @param filteredCount result count
     */
    public void setFilteredCount(long filteredCount) {
        this.filteredCount = filteredCount;
    }

    /**
     * Returns the post IDs liked by the filtered user.
     *
     * @return post IDs
     */
    public List<Integer> getPostIdsLikedByUser() {
        return postIdsLikedByUser;
    }

    /**
     * Sets the post IDs liked by the filtered user.
     *
     * @param postIdsLikedByUser post IDs
     */
    public void setPostIdsLikedByUser(List<Integer> postIdsLikedByUser) {
        this.postIdsLikedByUser = postIdsLikedByUser;
    }

    /**
     * Returns the user IDs who liked the filtered post.
     *
     * @return user IDs
     */
    public List<Integer> getUserIdsWhoLikedPost() {
        return userIdsWhoLikedPost;
    }

    /**
     * Sets the user IDs who liked the filtered post.
     *
     * @param userIdsWhoLikedPost user IDs
     */
    public void setUserIdsWhoLikedPost(List<Integer> userIdsWhoLikedPost) {
        this.userIdsWhoLikedPost = userIdsWhoLikedPost;
    }

    /**
     * Returns whether the filtered user liked the filtered post.
     *
     * @return true if liked
     */
    public boolean isUserHasLikedPost() {
        return userHasLikedPost;
    }

    /**
     * Sets whether the filtered user liked the filtered post.
     *
     * @param userHasLikedPost like status
     */
    public void setUserHasLikedPost(boolean userHasLikedPost) {
        this.userHasLikedPost = userHasLikedPost;
    }

    /**
     * Returns the specific like record when both userId and postId are filtered.
     *
     * @return like record or null
     */
    public Like getSpecificLike() {
        return specificLike;
    }

    /**
     * Sets the specific like record when both userId and postId are filtered.
     *
     * @param specificLike like record
     */
    public void setSpecificLike(Like specificLike) {
        this.specificLike = specificLike;
    }
}
