package com.socialmedia.dto;

import com.socialmedia.entity.Like;

import java.time.LocalDate;
import java.util.List;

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

    public LikeFilterResultDTO() {
    }

    public Integer getFilteredUserId() {
        return filteredUserId;
    }

    public void setFilteredUserId(Integer filteredUserId) {
        this.filteredUserId = filteredUserId;
    }

    public Integer getFilteredPostId() {
        return filteredPostId;
    }

    public void setFilteredPostId(Integer filteredPostId) {
        this.filteredPostId = filteredPostId;
    }

    public LocalDate getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(LocalDate dateFrom) {
        this.dateFrom = dateFrom;
    }

    public LocalDate getDateTo() {
        return dateTo;
    }

    public void setDateTo(LocalDate dateTo) {
        this.dateTo = dateTo;
    }

    public List<Like> getFilteredLikes() {
        return filteredLikes;
    }

    public void setFilteredLikes(List<Like> filteredLikes) {
        this.filteredLikes = filteredLikes;
    }

    public long getFilteredCount() {
        return filteredCount;
    }

    public void setFilteredCount(long filteredCount) {
        this.filteredCount = filteredCount;
    }

    public List<Integer> getPostIdsLikedByUser() {
        return postIdsLikedByUser;
    }

    public void setPostIdsLikedByUser(List<Integer> postIdsLikedByUser) {
        this.postIdsLikedByUser = postIdsLikedByUser;
    }

    public List<Integer> getUserIdsWhoLikedPost() {
        return userIdsWhoLikedPost;
    }

    public void setUserIdsWhoLikedPost(List<Integer> userIdsWhoLikedPost) {
        this.userIdsWhoLikedPost = userIdsWhoLikedPost;
    }

    public boolean isUserHasLikedPost() {
        return userHasLikedPost;
    }

    public void setUserHasLikedPost(boolean userHasLikedPost) {
        this.userHasLikedPost = userHasLikedPost;
    }

    public Like getSpecificLike() {
        return specificLike;
    }

    public void setSpecificLike(Like specificLike) {
        this.specificLike = specificLike;
    }
}
