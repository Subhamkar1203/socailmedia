package com.socialmedia.service;

import com.socialmedia.dto.FeedResponseDTO;

public interface FeedService {
    FeedResponseDTO getFeed(Integer userId);
}