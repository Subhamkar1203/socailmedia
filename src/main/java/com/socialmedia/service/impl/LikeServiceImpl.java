package com.socialmedia.service.impl;

import com.socialmedia.dto.LikeRequestDTO;
import com.socialmedia.dto.LikeResponseDTO;
import com.socialmedia.entity.Like;
import com.socialmedia.entity.LikeType;
import com.socialmedia.repository.LikeRepository;
import com.socialmedia.service.LikeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implements all business logic for toggling and querying likes.
 */
@Service
@Transactional
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;

    public LikeServiceImpl(LikeRepository likeRepository) {
        this.likeRepository = likeRepository;
    }

    /**
     * Toggles a like on a post and returns the resulting state.
     *
     * @param request like toggle request
     * @return response DTO containing current state and count
     */
    @Override
    public LikeResponseDTO togglePostLike(LikeRequestDTO request) {
        return likeRepository.findByUserIdAndPostId(request.getUserId(), request.getPostId())
                .map(existingLike -> {
                    likeRepository.deleteByUserIdAndPostId(request.getUserId(), request.getPostId());
                    long count = likeRepository.countByPostId(request.getPostId());
                    return mapToResponseDTO(existingLike, false, count);
                })
                .orElseGet(() -> {
                    Like like = new Like(request.getUserId(), request.getPostId(), null, LikeType.POST);
                    Like savedLike = likeRepository.save(like);
                    long count = likeRepository.countByPostId(request.getPostId());
                    return mapToResponseDTO(savedLike, true, count);
                });
    }

    /**
     * Toggles a like on a comment and returns the resulting state.
     *
     * @param request like toggle request
     * @return response DTO containing current state and count
     */
    @Override
    public LikeResponseDTO toggleCommentLike(LikeRequestDTO request) {
        return likeRepository.findByUserIdAndCommentId(request.getUserId(), request.getCommentId())
                .map(existingLike -> {
                    likeRepository.deleteByUserIdAndCommentId(request.getUserId(), request.getCommentId());
                    long count = likeRepository.countByCommentId(request.getCommentId());
                    return mapToResponseDTO(existingLike, false, count);
                })
                .orElseGet(() -> {
                    Like like = new Like(request.getUserId(), null, request.getCommentId(), LikeType.COMMENT);
                    Like savedLike = likeRepository.save(like);
                    long count = likeRepository.countByCommentId(request.getCommentId());
                    return mapToResponseDTO(savedLike, true, count);
                });
    }

    /**
     * Returns the total like count for a post.
     *
     * @param postId post ID
     * @return like count
     */
    @Override
    public long getPostLikeCount(Long postId) {
        return likeRepository.countByPostId(postId);
    }

    /**
     * Returns the total like count for a comment.
     *
     * @param commentId comment ID
     * @return like count
     */
    @Override
    public long getCommentLikeCount(Long commentId) {
        return likeRepository.countByCommentId(commentId);
    }

    /**
     * Returns all user IDs who currently like a given post.
     *
     * @param postId post ID
     * @return user IDs
     */
    @Override
    public List<Long> getUserIdsByPostLike(Long postId) {
        return likeRepository.findAllByPostId(postId)
                .stream()
                .map(Like::getUserId)
                .collect(Collectors.toList());
    }

    /**
     * Checks whether a user currently likes a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return true when a like exists
     */
    @Override
    public boolean hasUserLikedPost(Long userId, Long postId) {
        return likeRepository.existsByUserIdAndPostId(userId, postId);
    }

    /**
     * Maps a like entity and aggregate data into the response DTO.
     *
     * @param like like entity
     * @param liked resulting like state after toggle
     * @param count current aggregate count
     * @return response DTO
     */
    private LikeResponseDTO mapToResponseDTO(Like like, boolean liked, long count) {
        return new LikeResponseDTO(
                like.getId(),
                like.getUserId(),
                like.getPostId(),
                like.getCommentId(),
                like.getLikeType(),
                like.getCreatedAt(),
                liked,
                count
        );
    }
}
