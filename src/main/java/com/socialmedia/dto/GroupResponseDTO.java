package com.socialmedia.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GroupResponseDTO {

    private Integer groupID;
    private String groupName;
    private Integer adminID;
}
