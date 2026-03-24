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

/**
 * REST controller for the Like module.
 */
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/likes")
public class LikeController {

    private final LikeService likeService;

    /**
     * Creates the controller with constructor injection.
     *
     * @param likeService Like service
     */
    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    /**
     * Likes a post and returns the saved like response.
     *
     * @param request like request body
     * @return created like response
     */
    @PostMapping
    public ResponseEntity<LikeResponseDTO> likePost(@RequestBody LikeRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(likeService.likePost(request));
    }

    /**
     * Unlikes a post for a user.
     *
     * @param userId user ID
     * @param postId post ID
     * @return unlike response
     */
    @DeleteMapping
    public ResponseEntity<LikeResponseDTO> unlikePost(@RequestParam Integer userId, @RequestParam Integer postId) {
        return ResponseEntity.ok(likeService.unlikePost(userId, postId));
    }

    /**
     * Toggles a like for a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return toggle response
     */
    @PostMapping("/toggle")
    public ResponseEntity<LikeResponseDTO> toggleLike(@RequestParam Integer userId, @RequestParam Integer postId) {
        return ResponseEntity.ok(likeService.toggleLike(userId, postId));
    }

    /**
     * Returns the like count for a post.
     *
     * @param postId post ID
     * @return count response
     */
    @GetMapping("/count")
    public ResponseEntity<LikeResponseDTO> getLikeCount(@RequestParam Integer postId) {
        return ResponseEntity.ok(likeService.getLikeCount(postId));
    }

    /**
     * Checks if a user has liked a post.
     *
     * @param userId user ID
     * @param postId post ID
     * @return check response
     */
    @GetMapping("/check")
    public ResponseEntity<LikeResponseDTO> checkLike(@RequestParam Integer userId, @RequestParam Integer postId) {
        return ResponseEntity.ok(likeService.checkLike(userId, postId));
    }

    /**
     * Returns all user IDs who liked a post.
     *
     * @param postId post ID
     * @return map containing user IDs
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getUsersWhoLiked(@RequestParam Integer postId) {
        Map<String, Object> response = new HashMap<>();
        response.put("postId", postId);
        response.put("likedByUserIds", likeService.getUsersWhoLikedPost(postId));
        return ResponseEntity.ok(response);
    }

    /**
     * Returns all post IDs liked by a user.
     *
     * @param userId user ID
     * @return map containing post IDs
     */
    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getPostsLikedByUser(@RequestParam Integer userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("likedPostIds", likeService.getPostsLikedByUser(userId));
        return ResponseEntity.ok(response);
    }

    /**
     * Returns all like records.
     *
     * @return all likes
     */
    @GetMapping("/all")
    public ResponseEntity<List<Like>> getAllLikes() {
        return ResponseEntity.ok(likeService.getAllLikes());
    }

    /**
     * Returns one like by its ID.
     *
     * @param likeId like ID
     * @return like record
     */
    @GetMapping("/{likeId}")
    public ResponseEntity<Like> getLikeById(@PathVariable Integer likeId) {
        return ResponseEntity.ok(likeService.getLikeById(likeId));
    }

    /**
     * Deletes one like by its ID.
     *
     * @param likeId like ID
     * @return success message
     */
    @DeleteMapping("/{likeId}")
    public ResponseEntity<Map<String, String>> deleteLikeById(@PathVariable Integer likeId) {
        likeService.deleteLikeById(likeId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Like deleted successfully");
        return ResponseEntity.ok(response);
    }
}
