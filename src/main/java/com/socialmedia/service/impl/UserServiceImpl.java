package com.socialmedia.service.impl;

import com.socialmedia.dto.UpdateProfileRequest;
import com.socialmedia.entity.User;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User getUserById(Integer userID) {
        Optional<User> user = userRepository.findById(userID);
        return user.orElse(null);
    }

    @Override
    public List<User> searchUsers(String username) {
        return userRepository
                .findByUsernameContainingIgnoreCase(username);
    }

    @Override
    public String updateProfile(Integer userID, UpdateProfileRequest request) {
        Optional<User> optionalUser = userRepository.findById(userID);

        if (optionalUser.isEmpty()) {
            return "User not found!";
        }

        User user = optionalUser.get();
        user.setUsername(request.getUsername());
        user.setProfilePicture(request.getProfilePicture());
        userRepository.save(user);

        return "Profile updated successfully!";
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
