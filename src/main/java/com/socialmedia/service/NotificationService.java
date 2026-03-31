package com.socialmedia.service;

import com.socialmedia.dto.NotificationResponseDTO;

import java.util.List;

public interface NotificationService {

    List<NotificationResponseDTO> getNotifications(Integer userID);

    List<NotificationResponseDTO> getNotifications(Integer userID, String username);

    NotificationResponseDTO getNotificationForUser(Integer userID, Integer notificationID);

    void createNotification(Integer userId, String message);
}
