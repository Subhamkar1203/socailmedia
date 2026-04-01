package com.socialmedia.service.impl;

import com.socialmedia.dto.*;
import com.socialmedia.entity.Like;
import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import com.socialmedia.exception.LikeAlreadyExistsException;
import com.socialmedia.exception.LikeNotFoundException;
import com.socialmedia.repository.LikeRepository;
import com.socialmedia.repository.PostsRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.LikeService;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final PostsRepository postsRepository;

    public LikeServiceImpl(LikeRepository likeRepository,
                           UserRepository userRepository,
                           PostsRepository postsRepository) {
        this.likeRepository = likeRepository;
        this.userRepository = userRepository;
        this.postsRepository = postsRepository;
    }

    @Override
    public LikeResponseDTO likePost(LikeRequestDTO request) {

        if (likeRepository.existsByUserUserIDAndPostPostID(
                request.getUserId(), request.getPostId())) {
            throw new LikeAlreadyExistsException("Already liked");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Posts post = postsRepository.findById(request.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Integer maxId = likeRepository.findMaxLikeId();
        Integer newId = (maxId == null) ? 10001 : maxId + 1;

        Like like = new Like();
        like.setLikeId(newId);
        like.setUser(user);
        like.setPost(post);

        Like saved = likeRepository.save(like);

        LikeResponseDTO res = new LikeResponseDTO();
        res.setLikeId(saved.getLikeId());
        res.setUserId(user.getUserID());
        res.setUsername(user.getUsername());
        res.setPostId(post.getPostID());
        res.setCreatedAt(saved.getCreatedAt());
        res.setLiked(true);
        res.setLikeCount(likeRepository.countByPostPostID(post.getPostID()));
        res.setMessage("Liked");

        return res;
    }

    @Override
    public LikeResponseDTO unlikePost(Integer userId, Integer postId) {

        if (!likeRepository.existsByUserUserIDAndPostPostID(userId, postId)) {
            throw new LikeNotFoundException("Like not found");
        }

        likeRepository.deleteByUserIdAndPostId(userId, postId);

        LikeResponseDTO res = new LikeResponseDTO();
        res.setUserId(userId);
        res.setPostId(postId);
        res.setLiked(false);
        res.setLikeCount(likeRepository.countByPostPostID(postId));
        res.setMessage("Unliked");

        return res;
    }

    @Override
    public LikeResponseDTO toggleLike(Integer userId, Integer postId) {

        if (likeRepository.existsByUserUserIDAndPostPostID(userId, postId)) {
            return unlikePost(userId, postId);
        }

        LikeRequestDTO req = new LikeRequestDTO();
        req.setUserId(userId);
        req.setPostId(postId);

        return likePost(req);
    }

    @Override
    public LikeResponseDTO getLikeCount(Integer postId) {

        LikeResponseDTO res = new LikeResponseDTO();
        res.setPostId(postId);
        res.setLikeCount(likeRepository.countByPostPostID(postId));
        res.setMessage("Count fetched");

        return res;
    }

    @Override
    public LikeResponseDTO checkLike(Integer userId, Integer postId) {

        LikeResponseDTO res = new LikeResponseDTO();

        Optional<Like> optionalLike =
                likeRepository.findByUserUserIDAndPostPostID(userId, postId);

        long count = likeRepository.countByPostPostID(postId);

        if (optionalLike.isPresent()) {
            Like like = optionalLike.get();

            res.setLikeId(like.getLikeId());
            res.setUserId(userId);
            res.setUsername(like.getUser().getUsername());
            res.setPostId(postId);
            res.setCreatedAt(like.getCreatedAt());
            res.setLiked(true);
            res.setLikeCount(count);
            res.setMessage("Liked");

        } else {
            res.setUserId(userId);
            res.setPostId(postId);
            res.setLiked(false);
            res.setLikeCount(count);
            res.setMessage("Not liked");
        }

        return res;
    }

    @Override
    public List<Integer> getUsersWhoLikedPost(Integer postId) {

        List<Like> likes = likeRepository.findByPostPostID(postId);
        List<Integer> list = new ArrayList<>();

        for (Like l : likes) {
            list.add(l.getUser().getUserID());
        }

        return list;
    }

    @Override
    public List<Integer> getPostsLikedByUser(Integer userId) {

        List<Like> likes = likeRepository.findByUserUserID(userId);
        List<Integer> list = new ArrayList<>();

        for (Like l : likes) {
            list.add(l.getPost().getPostID());
        }

        return list;
    }

    @Override
    public List<Like> getAllLikes() {
        return likeRepository.findAll();
    }

    @Override
    public Like getLikeById(Integer likeId) {
        return likeRepository.findById(likeId)
                .orElseThrow(() -> new LikeNotFoundException("Like not found"));
    }

    @Override
    public void deleteLikeById(Integer likeId) {

        if (!likeRepository.existsById(likeId)) {
            throw new LikeNotFoundException("Like not found");
        }

        likeRepository.deleteById(likeId);
    }

    @Override
    public long getTotalLikes() {
        return likeRepository.count();
    }

    @Override
    public long getTotalPostsLiked() {
        return likeRepository.countDistinctPostIds();
    }

    @Override
    public long getTotalUsersWhoLiked() {
        return likeRepository.countDistinctUserIds();
    }

    @Override
    public Integer getMostLikedPostId() {
        List<Integer> list = likeRepository.findMostLikedPostIds();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public LikeDashboardDTO getDashboardData() {
        return new LikeDashboardDTO();
    }

    @Override
    public List<UserLikeSummaryDTO> getUserWiseLikes() {
        return new ArrayList<>();
    }

    @Override
    public List<PostLikeSummaryDTO> getPostWiseLikes() {
        return new ArrayList<>();
    }

    @Override
    public LikeFilterResultDTO filterLikes(
            Integer userId,
            Integer postId,
            LocalDate dateFrom,
            LocalDate dateTo) {

        List<Like> likes = likeRepository.findAll();
        List<Like> filtered = new ArrayList<>();

        for (Like like : likes) {

            boolean match = true;

            if (userId != null && !like.getUser().getUserID().equals(userId)) {
                match = false;
            }

            if (postId != null && !like.getPost().getPostID().equals(postId)) {
                match = false;
            }

            if (match) {
                filtered.add(like);
            }
        }

        LikeFilterResultDTO result = new LikeFilterResultDTO();
        result.setTotal(filtered.size());
        result.setLikes(filtered);

        return result;
    }
}