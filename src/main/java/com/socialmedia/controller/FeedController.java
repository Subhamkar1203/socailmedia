package com.socialmedia.controller;

import com.socialmedia.dto.FeedResponseDTO;
import com.socialmedia.service.FeedService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feed")
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<FeedResponseDTO> getFeed(@PathVariable Integer userId) {
        return ResponseEntity.ok(feedService.getFeed(userId));
    }

    @GetMapping("/{userId}/limit/{limit}")
    public ResponseEntity<FeedResponseDTO> getFeedWithLimit(@PathVariable Integer userId,
                                                            @PathVariable Integer limit) {
        return ResponseEntity.ok(feedService.getFeedWithLimit(userId, limit));
    }

    @GetMapping("/{userId}/page/{page}/size/{size}")
    public ResponseEntity<FeedResponseDTO> getFeedPaginated(@PathVariable Integer userId,
                                                            @PathVariable Integer page,
                                                            @PathVariable Integer size) {
        return ResponseEntity.ok(feedService.getFeedPaginated(userId, page, size));
    }

    @GetMapping("/{userId}/friends")
    public ResponseEntity<FeedResponseDTO> getFriendsFeed(@PathVariable Integer userId) {
        return ResponseEntity.ok(feedService.getFriendsFeed(userId));
    }

    @GetMapping("/{userId}/trending")
    public ResponseEntity<FeedResponseDTO> getTrendingFeed(@PathVariable Integer userId) {
        return ResponseEntity.ok(feedService.getTrendingFeed(userId));
    }
}