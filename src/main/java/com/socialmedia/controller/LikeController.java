package com.socialmedia.controller;

import com.socialmedia.dto.LikeRequestDTO;
import com.socialmedia.dto.LikeResponseDTO;
import com.socialmedia.entity.LikeType;
import com.socialmedia.service.LikeService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles HTTP endpoints for post and comment like actions.
 */
@Controller
@CrossOrigin(origins = "*")
@RequestMapping("/api/likes")
public class LikeController {

    private final LikeService likeService;

    public LikeController(LikeService likeService) {
        this.likeService = likeService;
    }

    /**
     * Toggles a like on a post for the given user and redirects back to the feed.
     *
     * @param postId the target post ID
     * @param userId the acting user ID
     * @return redirect to the feed page
     */
    @PostMapping("/post/{postId}")
    public String likePost(@PathVariable Long postId, @RequestParam Long userId) {
        try {
            LikeRequestDTO request = new LikeRequestDTO(userId, postId, null, LikeType.POST);
            LikeResponseDTO response = likeService.togglePostLike(request);
            return response.isLiked() ? "redirect:/feed" : "redirect:/feed";
        } catch (Exception exception) {
            return "redirect:/feed";
        }
    }

    /**
     * Toggles a like on a comment for the given user and redirects back to the feed.
     *
     * @param commentId the target comment ID
     * @param userId the acting user ID
     * @return redirect to the feed page
     */
    @PostMapping("/comment/{commentId}")
    public String likeComment(@PathVariable Long commentId, @RequestParam Long userId) {
        try {
            LikeRequestDTO request = new LikeRequestDTO(userId, null, commentId, LikeType.COMMENT);
            LikeResponseDTO response = likeService.toggleCommentLike(request);
            return response.isLiked() ? "redirect:/feed" : "redirect:/feed";
        } catch (Exception exception) {
            return "redirect:/feed";
        }
    }

    /**
     * Returns the total number of likes recorded for a post.
     *
     * @param postId the target post ID
     * @return response containing the like count or an error payload
     */
    @GetMapping("/post/{postId}/count")
    @ResponseBody
    public ResponseEntity<Map<String, Long>> getPostLikeCount(@PathVariable Long postId) {
        try {
            long likeCount = likeService.getPostLikeCount(postId);
            return ResponseEntity.ok(Map.of("likeCount", likeCount));
        } catch (Exception exception) {
            Map<String, Long> errorBody = new HashMap<>();
            errorBody.put("likeCount", -1L);
            return ResponseEntity.status(500).body(errorBody);
        }
    }

    /**
     * Returns the total number of likes recorded for a comment.
     *
     * @param commentId the target comment ID
     * @return response containing the like count or an error payload
     */
    @GetMapping("/comment/{commentId}/count")
    @ResponseBody
    public ResponseEntity<Map<String, Long>> getCommentLikeCount(@PathVariable Long commentId) {
        try {
            long likeCount = likeService.getCommentLikeCount(commentId);
            return ResponseEntity.ok(Map.of("likeCount", likeCount));
        } catch (Exception exception) {
            Map<String, Long> errorBody = new HashMap<>();
            errorBody.put("likeCount", -1L);
            return ResponseEntity.status(500).body(errorBody);
        }
    }

    /**
     * Loads the user IDs who liked a post and renders the post likes view.
     *
     * @param postId the target post ID
     * @param model the MVC model
     * @return the Thymeleaf view for post likes
     */
    @GetMapping("/post/{postId}/users")
    public String getUsersWhoLikedPost(@PathVariable Long postId, Model model) {
        try {
            List<Long> likedByUsers = likeService.getUserIdsByPostLike(postId);
            model.addAttribute("likedByUsers", likedByUsers);
            model.addAttribute("postId", postId);
            return "likes/post-likes";
        } catch (Exception exception) {
            model.addAttribute("likedByUsers", List.of());
            model.addAttribute("postId", postId);
            return "likes/post-likes";
        }
    }

    /**
     * Checks whether a specific user has liked a given post.
     *
     * @param postId the target post ID
     * @param userId the acting user ID
     * @return response containing the like state or an error payload
     */
    @GetMapping("/post/{postId}/check")
    @ResponseBody
    public ResponseEntity<Map<String, Boolean>> hasUserLikedPost(@PathVariable Long postId, @RequestParam Long userId) {
        try {
            boolean hasLiked = likeService.hasUserLikedPost(userId, postId);
            return ResponseEntity.ok(Map.of("hasLiked", hasLiked));
        } catch (Exception exception) {
            Map<String, Boolean> errorBody = new HashMap<>();
            errorBody.put("hasLiked", false);
            return ResponseEntity.status(500).body(errorBody);
        }
    }
}
