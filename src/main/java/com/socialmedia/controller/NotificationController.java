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

    @GetMapping
    public ResponseEntity<?> getNotificationsByFilters(
            @RequestParam(required = false) Integer userID,
            @RequestParam(required = false) String username) {
        try {
            List<NotificationResponseDTO> notifications = notificationService.getNotifications(userID, username);
            return ResponseEntity.ok(notifications);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{userID}")
    public ResponseEntity<?> getNotifications(@PathVariable Integer userID) {
        try {
            List<NotificationResponseDTO> notifications = notificationService.getNotifications(userID);
            return ResponseEntity.ok(notifications);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{userID}/{notificationID}")
    public ResponseEntity<?> getNotificationForUser(
            @PathVariable Integer userID,
            @PathVariable Integer notificationID) {
        try {
            NotificationResponseDTO notification = notificationService.getNotificationForUser(userID, notificationID);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
