package com.socialmedia.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Timestamp;

@Entity
@Table(name = "Notifications")
@Data
public class Notification {

    @Id
    @Column(name = "notificationID", columnDefinition = "INT")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer notificationID;

    @ManyToOne
    @JoinColumn(name = "userID")
    private User user;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "timestamp")
    private Timestamp timestamp;
}