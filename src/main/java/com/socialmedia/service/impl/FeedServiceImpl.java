package com.socialmedia.service.impl;

import com.socialmedia.dto.*;
import com.socialmedia.entity.*;
import com.socialmedia.repository.*;
import com.socialmedia.service.FeedService;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FeedServiceImpl implements FeedService {

    private final PostsRepository postRepo;
    private final CommentRepository commentRepo;
    private final LikeRepository likeRepo;
    private final FriendsRepository friendsRepository;
    private final UserRepository userRepository;

    public FeedServiceImpl(PostsRepository postRepo,
                           CommentRepository commentRepo,
                           LikeRepository likeRepo,
                           FriendsRepository friendsRepository,
                           UserRepository userRepository) {

        this.postRepo = postRepo;
        this.commentRepo = commentRepo;
        this.likeRepo = likeRepo;
        this.friendsRepository = friendsRepository;
        this.userRepository = userRepository;
    }

    @Override
    public FeedResponseDTO getFeed(Integer userId) {
        return buildFeed(userId, null, null, null, false);
    }

    @Override
    public FeedResponseDTO getFeedWithLimit(Integer userId, Integer limit) {
        return buildFeed(userId, limit, null, null, false);
    }

    @Override
    public FeedResponseDTO getFeedPaginated(Integer userId, Integer page, Integer size) {
        return buildFeed(userId, null, page, size, false);
    }

    @Override
    public FeedResponseDTO getFriendsFeed(Integer userId) {
        return buildFeed(userId, null, null, null, true);
    }

    @Override
    public FeedResponseDTO getTrendingFeed(Integer userId) {
        FeedResponseDTO feed = buildFeed(userId, null, null, null, false);

        List<FeedItemDTO> sorted = feed.getFeedItems().stream()
                .sorted((a, b) -> Integer.compare(b.getLikeCount(), a.getLikeCount()))
                .collect(Collectors.toList());

        return FeedResponseDTO.builder()
                .userId(feed.getUserId())
                .friendsSummary(feed.getFriendsSummary())
                .totalPosts(sorted.size())
                .hasMore(false)
                .feedItems(sorted)
                .build();
    }

    private FeedResponseDTO buildFeed(Integer userId,
                                      Integer limit,
                                      Integer page,
                                      Integer size,
                                      boolean onlyFriends) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Integer> friendIds = new ArrayList<>(friendsRepository.findFriendIds(userId));

        List<Integer> feedUserIds = new ArrayList<>();

        if (onlyFriends) {
            feedUserIds.addAll(friendIds);
        } else {
            feedUserIds.addAll(friendIds);
            feedUserIds.add(userId);
        }

        List<String> friendNames = friendIds.stream()
                .map(id -> userRepository.findById(id)
                        .map(User::getUsername)
                        .orElse("Unknown"))
                .collect(Collectors.toList());

        String friendsSummary;

        if (friendNames.isEmpty()) {
            friendsSummary = user.getUsername() + " has no friends";
        } else if (friendNames.size() == 1) {
            friendsSummary = user.getUsername() + " is friends with " + friendNames.get(0);
        } else {
            friendsSummary = user.getUsername() + " is friends with " +
                    String.join(" and ", friendNames);
        }

        List<Posts> posts = postRepo.findByUser_UserIDIn(feedUserIds);

        List<Integer> postIds = posts.stream()
                .map(Posts::getPostID)
                .collect(Collectors.toList());

        if (postIds.isEmpty()) {
            return FeedResponseDTO.builder()
                    .userId(userId)
                    .friendsSummary(friendsSummary)
                    .totalPosts(0)
                    .hasMore(false)
                    .feedItems(Collections.emptyList())
                    .build();
        }

        List<Object[]> likeResults = likeRepo.countLikesByPostIds(postIds);

        Map<Integer, Integer> likeCountMap = new HashMap<>();
        for (Object[] row : likeResults) {
            likeCountMap.put((Integer) row[0], ((Long) row[1]).intValue());
        }

        List<Like> userLikes =
                likeRepo.findByUserUserIDAndPostPostIDIn(userId, postIds);

        Set<Integer> likedPostIds = new HashSet<>();
        for (Like l : userLikes) {
            likedPostIds.add(l.getPost().getPostID());
        }

        List<Comments> allComments =
                commentRepo.findByPost_PostIDIn(postIds);

        Map<Integer, List<CommentDTO>> commentMap = new HashMap<>();

        for (Comments c : allComments) {

            CommentDTO dto = CommentDTO.builder()
                    .commentId(c.getCommentId())
                    .userId(c.getUser().getUserID())
                    .username(c.getUser().getUsername())
                    .content(c.getCommentText())
                    .createdAt(c.getTimestamp())
                    .build();

            commentMap
                    .computeIfAbsent(c.getPost().getPostID(), k -> new ArrayList<>())
                    .add(dto);
        }

        List<FeedItemDTO> feedItems = posts.stream().map(post -> {

            Integer postId = post.getPostID();

            int likeCount = likeCountMap.getOrDefault(postId, 0);
            boolean isLiked = likedPostIds.contains(postId);

            List<CommentDTO> comments = commentMap
                    .getOrDefault(postId, new ArrayList<>());

            boolean isFriendPost = friendIds.contains(post.getUser().getUserID());

            return FeedItemDTO.builder()
                    .postId(postId)
                    .postOwnerId(post.getUser().getUserID())
                    .username(post.getUser().getUsername())
                    .content(post.getContent())
                    .createdAt(post.getTimestamp())
                    .likeCount(likeCount)
                    .isLiked(isLiked)
                    .commentCount(comments.size())
                    .comments(comments)
                    .profilePicture(null)
                    .isFriendPost(isFriendPost)
                    .build();

        }).collect(Collectors.toList());

        feedItems.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        int total = feedItems.size();

        if (page != null && size != null) {
            int start = page * size;
            int end = Math.min(start + size, total);
            if (start < total) {
                feedItems = feedItems.subList(start, end);
            } else {
                feedItems = Collections.emptyList();
            }
        }

        if (limit != null && limit < feedItems.size()) {
            feedItems = feedItems.subList(0, limit);
        }

        boolean hasMore = false;
        if (page != null && size != null) {
            hasMore = (page + 1) * size < total;
        } else if (limit != null) {
            hasMore = limit < total;
        }

        return FeedResponseDTO.builder()
                .userId(userId)
                .friendsSummary(friendsSummary)
                .totalPosts(total)
                .hasMore(hasMore)
                .feedItems(feedItems)
                .build();
    }
}