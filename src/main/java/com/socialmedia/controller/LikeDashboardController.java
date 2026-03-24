package com.socialmedia.controller;

import com.socialmedia.dto.LikeDashboardDTO;
import com.socialmedia.dto.LikeFilterResultDTO;
import com.socialmedia.service.LikeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/**
 * Renders the likes dashboard pages.
 */
@Controller
public class LikeDashboardController {

    private final LikeService likeService;

    public LikeDashboardController(LikeService likeService) {
        this.likeService = likeService;
    }

    /**
     * Shows the likes filter page with optional search filters.
     *
     * @param userId optional user ID
     * @param postId optional post ID
     * @param dateFrom optional start date
     * @param dateTo optional end date
     * @param model MVC model
     * @return filter page view
     */
    @GetMapping("/likes")
    public String likesDashboard(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer postId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            Model model) {

        try {
            model.addAttribute("totalLikes", likeService.getTotalLikes());
            model.addAttribute("totalPostsLiked", likeService.getTotalPostsLiked());
            model.addAttribute("totalUsersWhoLiked", likeService.getTotalUsersWhoLiked());
            model.addAttribute("mostLikedPostId", likeService.getMostLikedPostId());

            model.addAttribute("filterUserId", userId);
            model.addAttribute("filterPostId", postId);
            model.addAttribute("filterDateFrom", dateFrom);
            model.addAttribute("filterDateTo", dateTo);

            if (userId != null || postId != null || dateFrom != null || dateTo != null) {
                LikeFilterResultDTO result = likeService.filterLikes(userId, postId, dateFrom, dateTo);
                model.addAttribute("filterResult", result);
                model.addAttribute("hasFilter", true);
            } else {
                model.addAttribute("hasFilter", false);
            }
        } catch (Exception exception) {
            model.addAttribute("dashboardError", exception.getMessage());
            model.addAttribute("totalLikes", 0L);
            model.addAttribute("totalPostsLiked", 0L);
            model.addAttribute("totalUsersWhoLiked", 0L);
            model.addAttribute("mostLikedPostId", null);
            model.addAttribute("hasFilter", false);
        }

        return "likes/filter";
    }

    /**
     * Shows the full likes dashboard page.
     *
     * @param model MVC model
     * @return full dashboard view
     */
    @GetMapping("/all-likes")
    public String allLikes(Model model) {
        try {
            LikeDashboardDTO dashboard = likeService.getDashboardData();
            model.addAttribute("dashboard", dashboard);
        } catch (Exception exception) {
            model.addAttribute("dashboard", new LikeDashboardDTO());
            model.addAttribute("dashboardError", exception.getMessage());
        }
        return "likes/dashboard";
    }
}
