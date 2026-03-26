package com.socialmedia.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "`Groups`")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@EqualsAndHashCode
public class Groups {

    @Id
    @Column(name = "groupID")
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Integer groupID;

    @Column(name = "groupName")
    private String groupName;

    @ManyToOne
    @JoinColumn(name ="adminID")
    private User adminID;



}
