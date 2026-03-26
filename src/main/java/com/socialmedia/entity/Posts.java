package com.socialmedia.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name="Posts")
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Posts {
    @Id
    @Column(name = "postID", columnDefinition = "INT")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private int postID;
    @ManyToOne
    @JoinColumn(name="userID")
    private User userID;
    @Column(name="content",columnDefinition ="TEXT")
    private String content;
    @Column(name = "timestamp", columnDefinition = "TIMESTAMP")
    private LocalDateTime timestamp;
    @OneToMany(mappedBy = "postId")
    private List<Like> likes;
}
