package com.socialmedia.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "`Groups`")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Groups {

    @Id
    @Column(name = "groupID")
    private Integer groupID;

    @Column(name = "groupName")
    private String groupName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "adminID")
    private User admin;
}
