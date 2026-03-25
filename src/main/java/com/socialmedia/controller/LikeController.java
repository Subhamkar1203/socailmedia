package com.socialmedia.controller;

import com.socialmedia.dto.LikeRequestDTO;
import com.socialmedia.dto.LikeResponseDTO;
import com.socialmedia.entity.Like;
import com.socialmedia.service.LikeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/likes")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    @PostMapping
    public ResponseEntity<LikeResponseDTO> likePost(@RequestBody LikeRequestDTO request) {
        LikeResponseDTO response = likeService.likePost(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping
    public ResponseEntity<LikeResponseDTO> unlikePost(@RequestParam Integer userId, @RequestParam Integer postId) {
        LikeResponseDTO response = likeService.unlikePost(userId, postId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/toggle")
    public ResponseEntity<LikeResponseDTO> toggleLike(@RequestParam Integer userId, @RequestParam Integer postId) {
        LikeResponseDTO response = likeService.toggleLike(userId, postId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count")
    public ResponseEntity<LikeResponseDTO> getLikeCount(@RequestParam Integer postId) {
        LikeResponseDTO response = likeService.getLikeCount(postId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check")
    public ResponseEntity<LikeResponseDTO> checkLike(@RequestParam Integer userId, @RequestParam Integer postId) {
        LikeResponseDTO response = likeService.checkLike(userId, postId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getUsersWhoLiked(@RequestParam Integer postId) {
        Map<String, Object> response = new HashMap<>();
        response.put("postId", postId);
        response.put("likedByUserIds", likeService.getUsersWhoLikedPost(postId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getPostsLikedByUser(@RequestParam Integer userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("likedPostIds", likeService.getPostsLikedByUser(userId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Like>> getAllLikes() {
        List<Like> likes = likeService.getAllLikes();
        return ResponseEntity.ok(likes);
    }

    @GetMapping("/{likeId}")
    public ResponseEntity<Like> getLikeById(@PathVariable Integer likeId) {
        Like like = likeService.getLikeById(likeId);
        return ResponseEntity.ok(like);
    }

    @DeleteMapping("/{likeId}")
    public ResponseEntity<Map<String, String>> deleteLikeById(@PathVariable Integer likeId) {
        likeService.deleteLikeById(likeId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Like deleted successfully");
        return ResponseEntity.ok(response);
    }
}
