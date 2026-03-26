package com.socialmedia.dto;


import lombok.Data;

@Data
public class UserDTO
{
    private Integer userID;
    private String username;
    private String email;
    private String password;
    private byte[] profilePicture;
}
