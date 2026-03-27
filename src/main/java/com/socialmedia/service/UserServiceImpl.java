package com.socialmedia.service;

import com.socialmedia.dto.UpdateProfileRequest;
import com.socialmedia.dto.UserRequestDTO;
import com.socialmedia.dto.UserResponseDTO;
import com.socialmedia.entity.User;
import com.socialmedia.exception.ResourceNotFoundException;
import com.socialmedia.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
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

    @Override
    @Transactional
    public UserResponseDTO registerUser(UserRequestDTO requestDTO) {
        log.info("Registering user email={}", requestDTO.getEmail());
        User saved = userRepository.save(
                User.builder()
                        .username(requestDTO.getUsername())
                        .email(requestDTO.getEmail())
                        .password(requestDTO.getPassword())
                        .build());
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById2(Integer userId) {
        return toDTO(userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + userId)));
    }

    private UserResponseDTO toDTO(User u) {
        return UserResponseDTO.builder()
                .userId(u.getUserID())
                .username(u.getUsername())
                .email(u.getEmail())
                .build();
    }
}
