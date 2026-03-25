package com.socialmedia.controller;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // ── GET /notifications?userID=1 ───────────────────────────────────────────
    @GetMapping
    public ResponseEntity<?> getNotifications(@RequestParam Integer userID) {
        try {
            List<NotificationResponseDTO> notifications = notificationService.getNotifications(userID);
            return ResponseEntity.ok(notifications);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── POST /notifications/{id}/delete?userID=1 ─────────────────────────────
    @PostMapping("/{id}/delete")
    public ResponseEntity<?> deleteNotification(
            @PathVariable Integer id,
            @RequestParam Integer userID) {
        try {
            String message = notificationService.deleteNotification(id, userID);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}