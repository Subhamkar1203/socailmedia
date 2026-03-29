package com.socialmedia.service.impl;

import com.socialmedia.dto.NotificationResponseDTO;
import com.socialmedia.entity.Notification;
import com.socialmedia.entity.User;
import com.socialmedia.exception.UserNotFoundException;
import com.socialmedia.repository.NotificationRepository;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.NotificationService;
import org.springframework.stereotype.Service;
import java.sql.Timestamp;
import java.time.Instant;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    private NotificationResponseDTO toDTO(Notification notification) {
        return new NotificationResponseDTO(
                notification.getNotificationID(),
                notification.getUser().getUserID(),
                notification.getUser().getUsername(),
                notification.getContent(),
                notification.getTimestamp());
    }

    @Override
    public void createNotification(Integer userId, String message) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        Integer maxId = notificationRepository.findMaxNotificationId();
        int newId = (maxId == null) ? 1 : maxId + 1;

        Notification notification = new Notification();
        notification.setNotificationID(newId);
        notification.setUser(user);
        notification.setContent(message);
        notification.setTimestamp(Timestamp.from(Instant.now()));

        notificationRepository.save(notification);
    }

    @Override
    public List<NotificationResponseDTO> getNotifications(Integer userID) {

        User user = userRepository.findById(userID)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userID));

        return notificationRepository.findByUserOrderByTimestampDesc(user)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public String deleteNotification(Integer notificationID, Integer userID) {

        Notification notification = notificationRepository.findById(notificationID)
                .orElseThrow(() -> new RuntimeException("Notification not found with ID: " + notificationID));

        if (!notification.getUser().getUserID().equals(userID)) {
            throw new RuntimeException(
                    "Unauthorized: Notification does not belong to user ID " + userID);
        }

        notificationRepository.delete(notification);

        return "Notification " + notificationID + " deleted successfully.";
    }
}