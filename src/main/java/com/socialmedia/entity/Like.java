package com.socialmedia.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Likes")
@Getter
@Setter
@NoArgsConstructor
public class Like {

    @Id
    @Column(name = "likeID")
    private Integer likeId;

    @ManyToOne
    @JoinColumn(name = "userID", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne
    @JoinColumn(name = "postID", nullable = false)
    @JsonIgnore
    private Posts post;


    @Column(name = "timestamp", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    public Integer getUserId() {
        return user.getUserID();
    }
    public Integer getPostId() {
        return post.getPostID();
    }
}