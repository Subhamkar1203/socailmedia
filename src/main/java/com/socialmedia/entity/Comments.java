package com.socialmedia.entity;

import com.socialmedia.entity.Posts;
import com.socialmedia.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;
@Entity
@Getter
@Setter
@Table(name="Comments")
@NoArgsConstructor
@AllArgsConstructor
public class Comments {
    @Id
    @Column(name = "commentID", columnDefinition = "INT")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private int commentID;
    @OneToOne
    @JoinColumn(name="postID")
    private Posts postID;
    @OneToOne
    @JoinColumn(name="userID")
    private User userID;
    @Column(name = "Comment_text", columnDefinition = "TEXT")
    private String Comment_text;
    @Column(name = "timestamp", columnDefinition = "TIMESTAMP")
    private LocalTime timestamp;
}
