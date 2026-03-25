package com.socialmedia.dto;

import com.socialmedia.entity.Like;

import java.util.List;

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

    public long getTotalLikes() {
        return totalLikes;
    }

    public void setTotalLikes(long totalLikes) {
        this.totalLikes = totalLikes;
    }

    public long getTotalPostsLiked() {
        return totalPostsLiked;
    }

    public void setTotalPostsLiked(long totalPostsLiked) {
        this.totalPostsLiked = totalPostsLiked;
    }

    public long getTotalUsersWhoLiked() {
        return totalUsersWhoLiked;
    }

    public void setTotalUsersWhoLiked(long totalUsersWhoLiked) {
        this.totalUsersWhoLiked = totalUsersWhoLiked;
    }

    public Integer getMostLikedPostId() {
        return mostLikedPostId;
    }

    public void setMostLikedPostId(Integer mostLikedPostId) {
        this.mostLikedPostId = mostLikedPostId;
    }

    public long getMostLikedPostCount() {
        return mostLikedPostCount;
    }

    public void setMostLikedPostCount(long mostLikedPostCount) {
        this.mostLikedPostCount = mostLikedPostCount;
    }

    public List<UserLikeSummaryDTO> getUserLikeSummaries() {
        return userLikeSummaries;
    }

    public void setUserLikeSummaries(List<UserLikeSummaryDTO> userLikeSummaries) {
        this.userLikeSummaries = userLikeSummaries;
    }

    public List<PostLikeSummaryDTO> getPostLikeSummaries() {
        return postLikeSummaries;
    }

    public void setPostLikeSummaries(List<PostLikeSummaryDTO> postLikeSummaries) {
        this.postLikeSummaries = postLikeSummaries;
    }

    public List<Like> getAllLikes() {
        return allLikes;
    }

    public void setAllLikes(List<Like> allLikes) {
        this.allLikes = allLikes;
    }
}
