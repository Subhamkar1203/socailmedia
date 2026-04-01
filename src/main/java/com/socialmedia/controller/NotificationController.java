package com.socialmedia.controller;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/{userID}")
    public ResponseEntity<?> getNotifications(@PathVariable Integer userID) {
        try {
            List<NotificationResponseDTO> notifications = notificationService.getNotifications(userID);
            return ResponseEntity.ok(notifications);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/latest/{userID}")
    public ResponseEntity<?> getLatestNotifications(@PathVariable Integer userID) {
        try {
            return ResponseEntity.ok(notificationService.getLatestNotifications(userID));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/count/{userID}")
    public ResponseEntity<?> getNotificationCount(@PathVariable Integer userID) {
        try {
            return ResponseEntity.ok(notificationService.getNotificationCount(userID));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createNotification(@RequestParam Integer userID,
                                                @RequestParam String content) {
        try {
            return ResponseEntity.ok(notificationService.createNotificationResponse(userID, content));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
