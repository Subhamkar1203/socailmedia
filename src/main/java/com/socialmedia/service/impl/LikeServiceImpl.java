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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@Service
public class LikeServiceImpl implements LikeService {
    private final LikeRepository likeRepository;
    private final LikeDataService likeDataService;
    public LikeServiceImpl(LikeRepository likeRepository, LikeDataService likeDataService) {
        this.likeRepository = likeRepository;
        this.likeDataService = likeDataService;
    }
    @Override
    public LikeResponseDTO likePost(LikeRequestDTO request) {
        if (likeRepository.existsByUserIdAndPostId(request.getUserId(), request.getPostId())) {
            throw new LikeAlreadyExistsException("User " + request.getUserId() + " has already liked post " + request.getPostId());
        }

        Like like = new Like();
        like.setUserId(request.getUserId());
        like.setPostId(request.getPostId());
        Like savedLike = likeRepository.save(like);
        LikeResponseDTO response = new LikeResponseDTO();
        response.setLikeId(savedLike.getLikeId());
        response.setUserId(savedLike.getUserId());
        response.setPostId(savedLike.getPostId());
        response.setCreatedAt(savedLike.getCreatedAt());
        response.setLiked(true);
        response.setLikeCount(likeRepository.countByPostId(request.getPostId()));
        response.setMessage("Post liked successfully");
        return response;
    }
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

        Like savedLike = likeRepository.save(like);

        LikeResponseDTO response = new LikeResponseDTO();
        response.setLikeId(savedLike.getLikeId());
        response.setUserId(savedLike.getUserId());
        response.setPostId(savedLike.getPostId());
        response.setCreatedAt(savedLike.getCreatedAt());
        response.setLiked(true);
        response.setLikeCount(likeRepository.countByPostId(postId));
        response.setMessage("Post liked");
        return response;
    }

    @Override
    public LikeResponseDTO getLikeCount(Integer postId) {
        LikeResponseDTO response = new LikeResponseDTO();
        response.setPostId(postId);
        response.setLikeCount(likeRepository.countByPostId(postId));
        response.setMessage("Like count fetched successfully");
        return response;
    }

    @Override
    public LikeResponseDTO checkLike(Integer userId, Integer postId) {
        boolean liked = likeRepository.existsByUserIdAndPostId(userId, postId);

        LikeResponseDTO response = new LikeResponseDTO();
        response.setUserId(userId);
        response.setPostId(postId);
        response.setLiked(liked);
        response.setLikeCount(likeRepository.countByPostId(postId));
        if (liked) {
            response.setMessage("User has liked this post");
        } else {
            response.setMessage("User has not liked this post");
        }
        return response;
    }

    @Override
    public List<Integer> getUsersWhoLikedPost(Integer postId) {
        List<Like> likes = likeRepository.findByPostId(postId);
        List<Integer> userIds = new ArrayList<>();

        for (Like like : likes) {
            userIds.add(like.getUserId());
        }

        return userIds;
    }

    @Override
    public List<Integer> getPostsLikedByUser(Integer userId) {
        List<Like> likes = likeRepository.findByUserId(userId);
        List<Integer> postIds = new ArrayList<>();

        for (Like like : likes) {
            postIds.add(like.getPostId());
        }

        return postIds;
    }

    @Override
    public List<Like> getAllLikes() {
        return likeRepository.findAll();
    }

    @Override
    public Like getLikeById(Integer likeId) {
        Optional<Like> like = likeRepository.findById(likeId);
        if (like.isEmpty()) {
            throw new LikeNotFoundException("Like not found with id: " + likeId);
        }
        return like.get();
    }

    @Override
    public void deleteLikeById(Integer likeId) {
        if (!likeRepository.existsById(likeId)) {
            throw new LikeNotFoundException("Like not found with id: " + likeId);
        }

        likeRepository.deleteById(likeId);
    }

    @Override
    public LikeDashboardDTO getDashboardData() {
        return likeDataService.getDashboardData();
    }

    @Override
    public List<UserLikeSummaryDTO> getUserWiseLikes() {
        return likeDataService.getUserWiseLikes();
    }

    @Override
    public List<PostLikeSummaryDTO> getPostWiseLikes() {
        return likeDataService.getPostWiseLikes();
    }

    @Override
    public long getTotalLikes() {
        return likeDataService.getTotalLikes();
    }

    @Override
    public long getTotalPostsLiked() {
        return likeDataService.getTotalPostsLiked();
    }

    @Override
    public long getTotalUsersWhoLiked() {
        return likeDataService.getTotalUsersWhoLiked();
    }

    @Override
    public Integer getMostLikedPostId() {
        return likeDataService.getMostLikedPostId();
    }

    @Override
    public LikeFilterResultDTO filterLikes(Integer userId, Integer postId, LocalDate dateFrom, LocalDate dateTo) {
        return likeDataService.filterLikes(userId, postId, dateFrom, dateTo);
    }
}

