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
}