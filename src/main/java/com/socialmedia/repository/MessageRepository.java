package com.socialmedia.repository;

import com.socialmedia.entity.Message;
import com.socialmedia.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Integer> {

        @Query("SELECT m FROM Message m WHERE " +
                        "(m.sender = :user1 AND m.receiver = :user2) OR " +
                        "(m.sender = :user2 AND m.receiver = :user1) " +
                        "ORDER BY m.timestamp ASC")

        List<Message> findConversation(@Param("user1") User user1,
                        @Param("user2") User user2);

        @Query("""
                        SELECT m FROM Message m
                        JOIN FETCH m.sender
                        JOIN FETCH m.receiver
                        WHERE m.receiver.userID = :userId
                        """)
        List<Message> findMessagesForUser(@Param("userId") Integer userId);

        @Query("""
                        SELECT m FROM Message m
                        JOIN FETCH m.sender
                        JOIN FETCH m.receiver
                        WHERE m.sender.userID = :userId
                        ORDER BY m.timestamp DESC
                        """)
        List<Message> findSentMessages(@Param("userId") Integer userId);

        @Query("""
                        SELECT m FROM Message m
                        JOIN FETCH m.sender
                        JOIN FETCH m.receiver
                        WHERE m.receiver.userID = :userId
                        ORDER BY m.timestamp DESC
                        """)
        List<Message> findReceivedMessages(@Param("userId") Integer userId);

        @Query("""
                        SELECT m FROM Message m
                        JOIN FETCH m.sender
                        JOIN FETCH m.receiver
                        WHERE m.sender.userID = :userId OR m.receiver.userID = :userId
                        ORDER BY m.timestamp DESC
                        """)
        List<Message> findLatestMessages(@Param("userId") Integer userId);

        @Query("SELECT MAX(m.messageID) FROM Message m")
        Integer findMaxMessageId();
}
