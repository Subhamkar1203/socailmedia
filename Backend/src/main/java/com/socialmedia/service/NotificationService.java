package com.socialmedia.service;

import com.socialmedia.dto.NotificationResponseDTO;

import java.util.List;

public interface NotificationService {

    List<NotificationResponseDTO> getNotifications(Integer userID);

    void createNotification(Integer userId, String message);

    List<NotificationResponseDTO> getLatestNotifications(Integer userID);

    Long getNotificationCount(Integer userID);

    NotificationResponseDTO createNotificationResponse(Integer userId, String message);
}
