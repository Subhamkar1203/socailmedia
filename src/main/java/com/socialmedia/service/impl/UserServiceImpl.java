package com.socialmedia.service.impl;

import com.socialmedia.dto.UpdateProfileRequest;
import com.socialmedia.dto.UserResponseDTO;
import com.socialmedia.entity.User;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    private UserResponseDTO mapToDTO(User user) {
        return UserResponseDTO.builder()
                .userId(user.getUserID())
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }

    @Override
    public UserResponseDTO getUserById(Integer userID) {
        return userRepository.findById(userID)
                .map(this::mapToDTO)
                .orElse(null);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }


    @Override
    public List<UserResponseDTO> searchUsers(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .map(user -> List.of(mapToDTO(user)))
                .orElse(List.of());
    }

    @Override
    public String updateProfile(Integer userID, UpdateProfileRequest request) {
        User user = userRepository.findById(userID).orElse(null);

        if (user == null) {
            return "User not found!";
        }

        user.setUsername(request.getUsername());
        user.setProfilePicture(request.getProfilePicture());
        userRepository.save(user);

        return "Profile updated successfully!";
    }
    @Override
    public List<UserResponseDTO> getUsersSortedByUsername() {
        return userRepository.findAll()
                .stream()
                .sorted((u1, u2) -> u1.getUsername()
                        .compareToIgnoreCase(u2.getUsername()))
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public Long getUserCount() {
        return userRepository.count();
    }
}