package com.socialmedia.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "Posts")
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Posts {

    @Id
    @Column(name = "postID")
    private Integer postID;

    @ManyToOne
    @JoinColumn(name = "userID")
    private User user;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "timestamp", columnDefinition = "TIMESTAMP")
    private LocalDateTime timestamp;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    private List<Like> likes;
}