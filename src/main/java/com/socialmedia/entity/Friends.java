package com.socialmedia.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "Friends")
@Data
public class Friends {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "friendshipID", columnDefinition = "INT")
    private Integer friendshipID;

    @ManyToOne
    @JoinColumn(name = "userID1", nullable = false)
    private User userID1;

    @ManyToOne
    @JoinColumn(name = "userID2", nullable = false)
    private User userID2;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FriendStatus status;

    public enum FriendStatus {
        pending, accepted
    }
}