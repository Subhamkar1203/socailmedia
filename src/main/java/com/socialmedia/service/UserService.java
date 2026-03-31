package com.socialmedia.service;

import com.socialmedia.dto.UpdateProfileRequest;
import com.socialmedia.dto.UserResponseDTO;
import com.socialmedia.entity.User;

import java.util.List;

public interface UserService {


    UserResponseDTO getUserById(Integer userID);
    List<UserResponseDTO> searchUsers(String username);
    List<UserResponseDTO> getAllUsers();
    String updateProfile(Integer userID, UpdateProfileRequest request);
    List<UserResponseDTO> getUsersSortedByUsername();
    Long getUserCount();
}
