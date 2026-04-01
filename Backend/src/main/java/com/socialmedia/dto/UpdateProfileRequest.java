package com.socialmedia.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String username;
    private byte[] profilePicture;
}
