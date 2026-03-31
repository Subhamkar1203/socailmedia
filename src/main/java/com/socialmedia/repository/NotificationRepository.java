package com.socialmedia.repository;

import com.socialmedia.entity.Notification;
import com.socialmedia.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    List<Notification> findByUserOrderByTimestampDesc(User user);

    @Query("""
            SELECT n FROM Notification n
            WHERE (:userId IS NULL OR n.user.userID = :userId)
              AND (:username IS NULL OR LOWER(n.user.username) = LOWER(:username))
            ORDER BY n.timestamp DESC
            """)
    List<Notification> findByFilters(@Param("userId") Integer userId, @Param("username") String username);

    @Query("""
            SELECT n FROM Notification n
            WHERE n.notificationID = :notificationId
              AND n.user.userID = :userId
            """)
    Optional<Notification> findForUser(@Param("notificationId") Integer notificationId,
                                       @Param("userId") Integer userId);

    @Query("SELECT MAX(n.notificationID) FROM Notification n")
    Integer findMaxNotificationId();
}
