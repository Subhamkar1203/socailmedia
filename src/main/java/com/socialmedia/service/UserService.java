package com.socialmedia.service;

import com.socialmedia.dto.UpdateProfileRequest;
import com.socialmedia.entity.User;

import java.util.List;

public interface UserService {
    User getUserById(Integer userID);

    List<User> searchUsers(String username);

    String updateProfile(Integer userID, UpdateProfileRequest request);

    List<User> getAllUsers();
}
