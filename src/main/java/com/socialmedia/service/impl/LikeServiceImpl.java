package com.socialmedia.service.impl;

import com.socialmedia.dto.LikeDashboardDTO;
import com.socialmedia.dto.LikeFilterResultDTO;
import com.socialmedia.dto.LikeRequestDTO;
import com.socialmedia.dto.LikeResponseDTO;
import com.socialmedia.dto.PostLikeSummaryDTO;
import com.socialmedia.dto.UserLikeSummaryDTO;
import com.socialmedia.entity.Like;
import com.socialmedia.exception.LikeAlreadyExistsException;
import com.socialmedia.exception.LikeNotFoundException;
import com.socialmedia.repository.LikeRepository;
import com.socialmedia.service.LikeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for the Like module.
 */
@Service
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;

    /**
     * Creates the service with constructor injection.
     *
     * @param likeRepository Like repository
     */
    public LikeServiceImpl(LikeRepository likeRepository) {
        this.likeRepository = likeRepository;
    }

    /**
     * Likes a post if the user has not liked it already.
     *
     * @param request like request data
     * @return like response
     */
    @Override
    public LikeResponseDTO likePost(LikeRequestDTO request) {
        if (likeRepository.existsByUserIdAndPostId(request.getUserId(), request.getPostId())) {
            throw new LikeAlreadyExistsException(
                    "User " + request.getUserId() + " has already liked post " + request.getPostId());
        }

        Like like = new Like();
        like.setUserId(request.getUserId());
        like.setPostId(request.getPostId());
        Like saved = likeRepository.save(like);

        LikeResponseDTO response = new LikeResponseDTO();
        response.setLikeId(saved.getLikeId());
        response.setUserId(saved.getUserId());
        response.setPostId(saved.getPostId());
        response.setCreatedAt(saved.getCreatedAt());
        response.setLiked(true);
        response.setLikeCount(likeRepository.countByPostId(request.getPostId()));
        response.setMessage("Post liked successfully");
        return response;
    }

    /**
     * Unlikes a post if the like record exists.
     *
     * @param userId user ID
     * @param postId post ID
     * @return like response
     */
    @Override
    @Transactional
    public LikeResponseDTO unlikePost(Integer userId, Integer postId) {
        if (!likeRepository.existsByUserIdAndPostId(userId, postId)) {
            throw new LikeNotFoundException("Like not found for userId " + userId + " and postId " + postId);
        }

        likeRepository.deleteByUserIdAndPostId(userId, postId);

        LikeResponseDTO response = new LikeResponseDTO();
        response.setUserId(userId);
        response.setPostId(postId);
        response.setLiked(false);
        response.setLikeCount(likeRepository.countByPostId(postId));
        response.setMessage("Post unliked successfully");
        return response;
    }

    /**
     * Toggles a like for a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return like response
     */
    @Override
    @Transactional
    public LikeResponseDTO toggleLike(Integer userId, Integer postId) {
        if (likeRepository.existsByUserIdAndPostId(userId, postId)) {
            likeRepository.deleteByUserIdAndPostId(userId, postId);
            LikeResponseDTO response = new LikeResponseDTO();
            response.setUserId(userId);
            response.setPostId(postId);
            response.setLiked(false);
            response.setLikeCount(likeRepository.countByPostId(postId));
            response.setMessage("Post unliked");
            return response;
        }

        Like like = new Like();
        like.setUserId(userId);
        like.setPostId(postId);
        Like saved = likeRepository.save(like);

        LikeResponseDTO response = new LikeResponseDTO();
        response.setLikeId(saved.getLikeId());
        response.setUserId(saved.getUserId());
        response.setPostId(saved.getPostId());
        response.setCreatedAt(saved.getCreatedAt());
        response.setLiked(true);
        response.setLikeCount(likeRepository.countByPostId(postId));
        response.setMessage("Post liked");
        return response;
    }

    /**
     * Returns the total like count for a post.
     *
     * @param postId post ID
     * @return like response with count
     */
    @Override
    public LikeResponseDTO getLikeCount(Integer postId) {
        LikeResponseDTO response = new LikeResponseDTO();
        response.setPostId(postId);
        response.setLikeCount(likeRepository.countByPostId(postId));
        response.setMessage("Like count fetched successfully");
        return response;
    }

    /**
     * Checks whether a user has liked a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return like response with status
     */
    @Override
    public LikeResponseDTO checkLike(Integer userId, Integer postId) {
        boolean hasLiked = likeRepository.existsByUserIdAndPostId(userId, postId);
        LikeResponseDTO response = new LikeResponseDTO();
        response.setUserId(userId);
        response.setPostId(postId);
        response.setLiked(hasLiked);
        response.setLikeCount(likeRepository.countByPostId(postId));
        response.setMessage(hasLiked ? "User has liked this post" : "User has not liked this post");
        return response;
    }

    /**
     * Gets all user IDs who liked a post.
     *
     * @param postId post ID
     * @return user IDs
     */
    @Override
    public List<Integer> getUsersWhoLikedPost(Integer postId) {
        return likeRepository.findByPostId(postId)
                .stream()
                .map(Like::getUserId)
                .collect(Collectors.toList());
    }

    /**
     * Gets all post IDs liked by a user.
     *
     * @param userId user ID
     * @return post IDs
     */
    @Override
    public List<Integer> getPostsLikedByUser(Integer userId) {
        return likeRepository.findByUserId(userId)
                .stream()
                .map(Like::getPostId)
                .collect(Collectors.toList());
    }

    /**
     * Returns all like records.
     *
     * @return all likes
     */
    @Override
    public List<Like> getAllLikes() {
        return likeRepository.findAll();
    }

    /**
     * Returns one like by ID.
     *
     * @param likeId like ID
     * @return like record
     */
    @Override
    public Like getLikeById(Integer likeId) {
        return likeRepository.findById(likeId)
                .orElseThrow(() -> new LikeNotFoundException("Like not found with id: " + likeId));
    }

    /**
     * Deletes one like by ID.
     *
     * @param likeId like ID
     */
    @Override
    public void deleteLikeById(Integer likeId) {
        if (!likeRepository.existsById(likeId)) {
            throw new LikeNotFoundException("Like not found with id: " + likeId);
        }
        likeRepository.deleteById(likeId);
    }

    /**
     * Returns total likes across all records.
     *
     * @return total likes
     */
    @Override
    public long getTotalLikes() {
        return likeRepository.count();
    }

    /**
     * Returns total distinct posts that have likes.
     *
     * @return distinct post count
     */
    @Override
    public long getTotalPostsLiked() {
        return likeRepository.findAll().stream()
                .map(Like::getPostId)
                .distinct()
                .count();
    }

    /**
     * Returns total distinct users who created likes.
     *
     * @return distinct user count
     */
    @Override
    public long getTotalUsersWhoLiked() {
        return likeRepository.findAll().stream()
                .map(Like::getUserId)
                .distinct()
                .count();
    }

    /**
     * Returns the post ID with the highest number of likes.
     *
     * @return most liked post ID or null
     */
    @Override
    public Integer getMostLikedPostId() {
        Map<Integer, Long> postCounts = likeRepository.findAll().stream()
                .collect(Collectors.groupingBy(Like::getPostId, Collectors.counting()));

        return postCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    /**
     * Filters likes by user ID, post ID, and optional date range.
     *
     * @param userId optional user ID
     * @param postId optional post ID
     * @param dateFrom optional start date
     * @param dateTo optional end date
     * @return filter result DTO
     */
    @Override
    public LikeFilterResultDTO filterLikes(Integer userId, Integer postId, LocalDate dateFrom, LocalDate dateTo) {
        LikeFilterResultDTO result = new LikeFilterResultDTO();
        result.setFilteredUserId(userId);
        result.setFilteredPostId(postId);
        result.setDateFrom(dateFrom);
        result.setDateTo(dateTo);

        List<Like> likes;

        if (userId != null && postId != null) {
            Optional<Like> specificLike = likeRepository.findByUserIdAndPostId(userId, postId);
            likes = specificLike.map(List::of).orElse(List.of());
        } else if (userId != null) {
            likes = likeRepository.findByUserId(userId);
        } else if (postId != null) {
            likes = likeRepository.findByPostId(postId);
        } else {
            likes = likeRepository.findAll();
        }

        if (dateFrom != null || dateTo != null) {
            likes = likes.stream().filter(like -> {
                if (like.getCreatedAt() == null) {
                    return false;
                }
                LocalDate likeDate = like.getCreatedAt().toLocalDate();
                if (dateFrom != null && likeDate.isBefore(dateFrom)) {
                    return false;
                }
                if (dateTo != null && likeDate.isAfter(dateTo)) {
                    return false;
                }
                return true;
            }).collect(Collectors.toList());
        }

        likes = likes.stream()
                .sorted(Comparator.comparing(Like::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());

        if (userId != null && postId != null) {
            result.setUserHasLikedPost(!likes.isEmpty());
            result.setSpecificLike(likes.isEmpty() ? null : likes.get(0));
        } else if (userId != null) {
            result.setPostIdsLikedByUser(likes.stream().map(Like::getPostId).collect(Collectors.toList()));
        } else if (postId != null) {
            result.setUserIdsWhoLikedPost(likes.stream().map(Like::getUserId).collect(Collectors.toList()));
        }

        result.setFilteredLikes(likes);
        result.setFilteredCount(likes.size());
        return result;
    }

    /**
     * Builds dashboard data for the all-likes page.
     *
     * @return dashboard DTO
     */
    @Override
    public LikeDashboardDTO getDashboardData() {
        List<Like> allLikes = likeRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Like::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .collect(Collectors.toList());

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

    /**
     * Builds user-wise like summaries for the existing dashboard page.
     *
     * @return user summaries
     */
    @Override
    public List<UserLikeSummaryDTO> getUserWiseLikes() {
        return likeRepository.findAll().stream()
                .collect(Collectors.groupingBy(Like::getUserId))
                .entrySet()
                .stream()
                .map(entry -> new UserLikeSummaryDTO(
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream()
                                .map(like -> String.valueOf(like.getPostId()))
                                .collect(Collectors.joining(", ")),
                        entry.getValue().stream()
                                .map(Like::getCreatedAt)
                                .filter(createdAt -> createdAt != null)
                                .max(LocalDateTime::compareTo)
                                .orElse(null)
                ))
                .sorted(Comparator.comparingLong(UserLikeSummaryDTO::getTotalPostsLiked).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Builds post-wise like summaries for the existing dashboard page.
     *
     * @return post summaries
     */
    @Override
    public List<PostLikeSummaryDTO> getPostWiseLikes() {
        return likeRepository.findAll().stream()
                .collect(Collectors.groupingBy(Like::getPostId))
                .entrySet()
                .stream()
                .map(entry -> new PostLikeSummaryDTO(
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream()
                                .map(like -> String.valueOf(like.getUserId()))
                                .collect(Collectors.joining(", ")),
                        entry.getValue().stream()
                                .map(Like::getCreatedAt)
                                .filter(createdAt -> createdAt != null)
                                .min(LocalDateTime::compareTo)
                                .orElse(null)
                ))
                .sorted(Comparator.comparingLong(PostLikeSummaryDTO::getTotalLikes).reversed())
                .collect(Collectors.toList());
    }
}
