package com.socialmedia.repository;

import com.socialmedia.entity.Notification;
import com.socialmedia.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    List<Notification> findByUserOrderByTimestampDesc(User user);

    List<Notification> findTop5ByUserOrderByTimestampDesc(User user);

    long countByUser(User user);

    @Query("SELECT MAX(n.notificationID) FROM Notification n")
    Integer findMaxNotificationId();
}
