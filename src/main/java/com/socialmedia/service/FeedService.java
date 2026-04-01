package com.socialmedia.service;

import com.socialmedia.dto.FeedResponseDTO;

public interface FeedService {

    FeedResponseDTO getFeed(Integer userId);

    FeedResponseDTO getFeedWithLimit(Integer userId, Integer limit);

    FeedResponseDTO getFeedPaginated(Integer userId, Integer page, Integer size);

    FeedResponseDTO getFriendsFeed(Integer userId);

    FeedResponseDTO getTrendingFeed(Integer userId);
}