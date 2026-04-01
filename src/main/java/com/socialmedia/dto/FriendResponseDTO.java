package com.socialmedia.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FriendResponseDTO {

    private Integer friendshipID;
    private Integer userID1;
    private String username1;
    private Integer userID2;
    private String username2;
    private String status;
}