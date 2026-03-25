package com.socialmedia.repository;

import com.socialmedia.entity.Notification;
import com.socialmedia.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    // Get all notifications for a user, latest first
    List<Notification> findByUserOrderByTimestampDesc(User user);
}