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

    @DeleteMapping("/{id}/delete/{userID}")
    public ResponseEntity<?> deleteNotification(
            @PathVariable Integer id,
            @PathVariable Integer userID) {
        try {
            String message = notificationService.deleteNotification(id, userID);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}