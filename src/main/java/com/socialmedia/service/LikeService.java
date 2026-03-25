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

public interface LikeService {
    LikeResponseDTO likePost(LikeRequestDTO request);
    LikeResponseDTO unlikePost(Integer userId, Integer postId);
    LikeResponseDTO toggleLike(Integer userId, Integer postId);
    LikeResponseDTO getLikeCount(Integer postId);

    LikeResponseDTO checkLike(Integer userId, Integer postId);

    List<Integer> getUsersWhoLikedPost(Integer postId);

    List<Integer> getPostsLikedByUser(Integer userId);

    List<Like> getAllLikes();

    Like getLikeById(Integer likeId);

    void deleteLikeById(Integer likeId);

    LikeDashboardDTO getDashboardData();

    List<UserLikeSummaryDTO> getUserWiseLikes();

    List<PostLikeSummaryDTO> getPostWiseLikes();

    long getTotalLikes();

    long getTotalPostsLiked();

    long getTotalUsersWhoLiked();

    Integer getMostLikedPostId();

    LikeFilterResultDTO filterLikes(Integer userId, Integer postId, LocalDate dateFrom, LocalDate dateTo);
}
