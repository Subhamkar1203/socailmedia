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

@Controller
public class LikeDashboardController {

    private final LikeService likeService;

    public LikeDashboardController(LikeService likeService) {
        this.likeService = likeService;
    }

    @GetMapping("/likes")
    public String likesDashboard(
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) Integer postId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            Model model) {

        model.addAttribute("filterUserId", userId);
        model.addAttribute("filterPostId", postId);
        model.addAttribute("filterDateFrom", dateFrom);
        model.addAttribute("filterDateTo", dateTo);

        try {
            model.addAttribute("totalLikes", likeService.getTotalLikes());
            model.addAttribute("totalPostsLiked", likeService.getTotalPostsLiked());
            model.addAttribute("totalUsersWhoLiked", likeService.getTotalUsersWhoLiked());
            model.addAttribute("mostLikedPostId", likeService.getMostLikedPostId());

            boolean hasFilter = userId != null || postId != null || dateFrom != null || dateTo != null;
            model.addAttribute("hasFilter", hasFilter);

            if (hasFilter) {
                LikeFilterResultDTO result = likeService.filterLikes(userId, postId, dateFrom, dateTo);
                model.addAttribute("filterResult", result);
            }
        } catch (Exception e) {
            model.addAttribute("dashboardError", e.getMessage());
            model.addAttribute("totalLikes", 0L);
            model.addAttribute("totalPostsLiked", 0L);
            model.addAttribute("totalUsersWhoLiked", 0L);
            model.addAttribute("mostLikedPostId", null);
            model.addAttribute("hasFilter", false);
        }

        return "likes/filter";
    }

    @GetMapping("/all-likes")
    public String allLikes(Model model) {
        try {
            LikeDashboardDTO dashboard = likeService.getDashboardData();
            model.addAttribute("dashboard", dashboard);
        } catch (Exception e) {
            model.addAttribute("dashboard", new LikeDashboardDTO());
            model.addAttribute("dashboardError", e.getMessage());
        }

        return "likes/dashboard";
    }
}
