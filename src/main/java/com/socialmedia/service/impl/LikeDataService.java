package com.socialmedia.service.impl;

import com.socialmedia.dto.LikeDashboardDTO;
import com.socialmedia.dto.LikeFilterResultDTO;
import com.socialmedia.dto.PostLikeSummaryDTO;
import com.socialmedia.dto.UserLikeSummaryDTO;
import com.socialmedia.entity.Like;
import com.socialmedia.repository.LikeRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class LikeDataService {

    private final LikeRepository likeRepository;

    public LikeDataService(LikeRepository likeRepository) {
        this.likeRepository = likeRepository;
    }

    public LikeDashboardDTO getDashboardData() {
        List<Like> allLikes = likeRepository.findAll();
        sortLikesByNewest(allLikes);

        LikeDashboardDTO dashboard = new LikeDashboardDTO();
        dashboard.setTotalLikes(getTotalLikes());
        dashboard.setTotalPostsLiked(getTotalPostsLiked());
        dashboard.setTotalUsersWhoLiked(getTotalUsersWhoLiked());

        Integer mostLikedPostId = getMostLikedPostId();
        dashboard.setMostLikedPostId(mostLikedPostId);
        if (mostLikedPostId != null) {
            dashboard.setMostLikedPostCount(likeRepository.countByPostId(mostLikedPostId));
        }

        dashboard.setUserLikeSummaries(getUserWiseLikes());
        dashboard.setPostLikeSummaries(getPostWiseLikes());
        dashboard.setAllLikes(allLikes);
        return dashboard;
    }

    public List<UserLikeSummaryDTO> getUserWiseLikes() {
        List<Like> allLikes = likeRepository.findAll();
        Map<Integer, List<Like>> likesByUser = new HashMap<>();

        for (Like like : allLikes) {
            Integer userId = like.getUserId().getUserID();
            if (!likesByUser.containsKey(userId)) {
                likesByUser.put(userId, new ArrayList<>());
            }
            likesByUser.get(userId).add(like);
        }

        List<UserLikeSummaryDTO> summaryList = new ArrayList<>();
        for (Map.Entry<Integer, List<Like>> entry : likesByUser.entrySet()) {
            Integer userId = entry.getKey();
            List<Like> likes = entry.getValue();

            UserLikeSummaryDTO summary = new UserLikeSummaryDTO();
            summary.setUserId(userId);
            summary.setTotalPostsLiked(likes.size());
            summary.setPostIdsLiked(getPostIdsText(likes));
            summary.setLastLikedAt(getLatestTime(likes));
            summaryList.add(summary);
        }

        summaryList.sort((a, b) -> Long.compare(b.getTotalPostsLiked(), a.getTotalPostsLiked()));
        return summaryList;
    }

    public List<PostLikeSummaryDTO> getPostWiseLikes() {
        List<Like> allLikes = likeRepository.findAll();
        Map<Integer, List<Like>> likesByPost = new HashMap<>();

        for (Like like : allLikes) {
            Integer postId = like.getPostId().getPostID();
            if (!likesByPost.containsKey(postId)) {
                likesByPost.put(postId, new ArrayList<>());
            }
            likesByPost.get(postId).add(like);
        }

        List<PostLikeSummaryDTO> summaryList = new ArrayList<>();
        for (Map.Entry<Integer, List<Like>> entry : likesByPost.entrySet()) {
            Integer postId = entry.getKey();
            List<Like> likes = entry.getValue();

            PostLikeSummaryDTO summary = new PostLikeSummaryDTO();
            summary.setPostId(postId);
            summary.setTotalLikes(likes.size());
            summary.setLikedByUserIds(getUserIdsText(likes));
            summary.setFirstLikedAt(getEarliestTime(likes));
            summaryList.add(summary);
        }

        summaryList.sort((a, b) -> Long.compare(b.getTotalLikes(), a.getTotalLikes()));
        return summaryList;
    }

    public long getTotalLikes() {
        return likeRepository.count();
    }

    public long getTotalPostsLiked() {
        List<Like> allLikes = likeRepository.findAll();
        Set<Integer> postIds = new HashSet<>();

        for (Like like : allLikes) {
            postIds.add(like.getPostId().getPostID());
        }

        return postIds.size();
    }

    public long getTotalUsersWhoLiked() {
        List<Like> allLikes = likeRepository.findAll();
        Set<Integer> userIds = new HashSet<>();

        for (Like like : allLikes) {
            userIds.add(like.getUserId().getUserID());
        }

        return userIds.size();
    }

    public Integer getMostLikedPostId() {
        List<Like> allLikes = likeRepository.findAll();
        Map<Integer, Integer> countByPost = new HashMap<>();
        Integer mostLikedPostId = null;
        int highestCount = 0;

        for (Like like : allLikes) {
            Integer postId = like.getPostId().getPostID();
            int newCount = countByPost.getOrDefault(postId, 0) + 1;
            countByPost.put(postId, newCount);

            if (newCount > highestCount) {
                highestCount = newCount;
                mostLikedPostId = postId;
            }
        }

        return mostLikedPostId;
    }

    public LikeFilterResultDTO filterLikes(Integer userId, Integer postId, LocalDate dateFrom, LocalDate dateTo) {
        LikeFilterResultDTO result = new LikeFilterResultDTO();
        result.setFilteredUserId(userId);
        result.setFilteredPostId(postId);
        result.setDateFrom(dateFrom);
        result.setDateTo(dateTo);

        List<Like> likes = getLikesFromBasicFilter(userId, postId);

        if (dateFrom != null || dateTo != null) {
            List<Like> dateFilteredLikes = new ArrayList<>();
            for (Like like : likes) {
                if (like.getCreatedAt() == null) {
                    continue;
                }

                LocalDate likeDate = like.getCreatedAt().toLocalDate();
                boolean matches = true;

                if (dateFrom != null && likeDate.isBefore(dateFrom)) {
                    matches = false;
                }
                if (dateTo != null && likeDate.isAfter(dateTo)) {
                    matches = false;
                }

                if (matches) {
                    dateFilteredLikes.add(like);
                }
            }
            likes = dateFilteredLikes;
        }

        sortLikesByNewest(likes);

        if (userId != null && postId != null) {
            result.setUserHasLikedPost(!likes.isEmpty());
            if (!likes.isEmpty()) {
                result.setSpecificLike(likes.get(0));
            }
        } else if (userId != null) {
            result.setPostIdsLikedByUser(getPostIds(likes));
        } else if (postId != null) {
            result.setUserIdsWhoLikedPost(getUserIds(likes));
        }

        result.setFilteredLikes(likes);
        result.setFilteredCount(likes.size());
        return result;
    }

    private List<Like> getLikesFromBasicFilter(Integer userId, Integer postId) {
        if (userId != null && postId != null) {
            Optional<Like> like = likeRepository.findByUserIdAndPostId(userId, postId);
            List<Like> likes = new ArrayList<>();
            like.ifPresent(likes::add);
            return likes;
        }

        if (userId != null) {
            return new ArrayList<>(likeRepository.findByUserId(userId));
        }

        if (postId != null) {
            return new ArrayList<>(likeRepository.findByPostId(postId));
        }

        return new ArrayList<>(likeRepository.findAll());
    }

    private void sortLikesByNewest(List<Like> likes) {
        likes.sort((first, second) -> {
            LocalDateTime firstTime = first.getCreatedAt();
            LocalDateTime secondTime = second.getCreatedAt();

            if (firstTime == null && secondTime == null) {
                return 0;
            }
            if (firstTime == null) {
                return 1;
            }
            if (secondTime == null) {
                return -1;
            }
            return secondTime.compareTo(firstTime);
        });
    }

    private List<Integer> getPostIds(List<Like> likes) {
        List<Integer> postIds = new ArrayList<>();
        for (Like like : likes) {
            postIds.add(like.getPostId().getPostID());
        }
        return postIds;
    }

    private List<Integer> getUserIds(List<Like> likes) {
        List<Integer> userIds = new ArrayList<>();
        for (Like like : likes) {
            userIds.add(like.getUserId().getUserID());
        }
        return userIds;
    }

    private String getPostIdsText(List<Like> likes) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < likes.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(likes.get(i).getPostId());
        }
        return builder.toString();
    }

    private String getUserIdsText(List<Like> likes) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < likes.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(likes.get(i).getUserId());
        }
        return builder.toString();
    }

    private LocalDateTime getLatestTime(List<Like> likes) {
        LocalDateTime latest = null;
        for (Like like : likes) {
            LocalDateTime current = like.getCreatedAt();
            if (current != null && (latest == null || current.isAfter(latest))) {
                latest = current;
            }
        }
        return latest;
    }

    private LocalDateTime getEarliestTime(List<Like> likes) {
        LocalDateTime earliest = null;
        for (Like like : likes) {
            LocalDateTime current = like.getCreatedAt();
            if (current != null && (earliest == null || current.isBefore(earliest))) {
                earliest = current;
            }
        }
        return earliest;
    }
}
