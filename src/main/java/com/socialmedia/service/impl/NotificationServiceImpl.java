package com.socialmedia.service.impl;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.entity.Notification;
import com.socialmedia.entity.User;
import com.socialmedia.repository.NotificationRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    // ── Helper: Notification entity → DTO ────────────────────────────────────
    private NotificationResponseDTO toDTO(Notification n) {
        return new NotificationResponseDTO(
                n.getNotificationID(),
                n.getUser().getUserID(),
                n.getUser().getUsername(),
                n.getContent(),
                n.getTimestamp());
    }

    // ── 1. GET /notifications?userID= ────────────────────────────────────────
    @Override
    public List<NotificationResponseDTO> getNotifications(Integer userID) {

        User user = userRepository.findById(userID)
                .orElseThrow(() -> new RuntimeException("User not found: " + userID));

        return notificationRepository.findByUserOrderByTimestampDesc(user)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── 2. POST /notifications/{id}/delete?userID= ───────────────────────────
    @Override
    public String deleteNotification(Integer notificationID, Integer userID) {

        Notification notification = notificationRepository.findById(notificationID)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationID));

        if (!notification.getUser().getUserID().equals(userID)) {
            throw new RuntimeException("This notification does not belong to user: " + userID);
        }

        notificationRepository.delete(notification);
        return "Notification " + notificationID + " deleted successfully.";
    }
}