package com.socialmedia.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Timestamp;

@Entity
@Table(name = "Messages")
@Data
public class Message {

    @Id
    @Column(name = "messageID", columnDefinition = "INT")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer messageID;

    @ManyToOne
    @JoinColumn(name = "senderID", nullable = false)
    private User sender;//many sender to one user

    @ManyToOne
    @JoinColumn(name = "receiverID", nullable = false)
    private User receiver;

    @Column(name = "message_text", columnDefinition = "TEXT")
    private String messageText;

    @Column(name = "timestamp")
    private Timestamp timestamp;
}