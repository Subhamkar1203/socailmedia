package com.socialmedia.service;

import com.socialmedia.dto.NotificationResponseDTO;

import java.util.List;

public interface NotificationService {

    List<NotificationResponseDTO> getNotifications(Integer userID);

    String deleteNotification(Integer notificationID, Integer userID);

    void createNotification(Integer userId, String message);
}