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
    private User userID1;//many friends getting request from one user

    @ManyToOne
    @JoinColumn(name = "userID2", nullable = false)
    private User userID2;//many friends sending request to one user

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FriendStatus status;

    public enum FriendStatus {
        pending, accepted
    }
}