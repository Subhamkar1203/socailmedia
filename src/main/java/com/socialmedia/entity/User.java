package com.socialmedia.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name="users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@Builder
public class User {

    @Id
    @Column(name = "userID", columnDefinition = "INT")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer userID;

    @Column(name = "username", nullable = false, columnDefinition = "VARCHAR(255)")
    private String username;

    @Column(name = "email", nullable = false, columnDefinition = "VARCHAR(255)")
    private String email;

    @Column(name = "password", nullable = false, columnDefinition = "VARCHAR(255)")
    private String password;

    @Lob
    @Column(name = "profile_picture", columnDefinition = "BLOB")
    private byte[] profilePicture;

    @OneToMany(mappedBy = "userID",fetch = FetchType.LAZY)
    private List<Posts> posts;

    @OneToMany(mappedBy ="userId",fetch=FetchType.LAZY )
    private List<Like> likes;

    @OneToMany(mappedBy="userID1",fetch=FetchType.LAZY)
    private List<Friends> sendRequest;

    @OneToMany(mappedBy = "userID2",fetch=FetchType.LAZY)
    private List<Friends> ReceiveRequest;

    @OneToMany(mappedBy = "sender",fetch=FetchType.LAZY)//no message it is receiving by multiple sender
    private List<Message> send;

    @OneToMany(mappedBy = "receiver",fetch=FetchType.LAZY)
    private List<Message> receive;//no message sending to multiple receiver

    @OneToMany(mappedBy ="user",fetch=FetchType.LAZY )
    private List<Notification> notification;//one user getting multiple notification

    @OneToMany(mappedBy ="adminID",fetch=FetchType.LAZY)
    private List<Groups> groups;

}