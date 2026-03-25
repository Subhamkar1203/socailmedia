package com.socialmedia.service;

import com.socialmedia.entity.User;
import com.socialmedia.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User getUserById(Integer userID) {

        Optional<User> user = userRepository.findById(userID);
        return user.orElse(null);
    }
    public List<User> searchUsers(String username) {

        return userRepository.findByUsernameContainingIgnoreCase(username);
    }

    public User updateUser(Integer userID, User updatedUser) {

        Optional<User> optionalUser = userRepository.findById(userID);

        if (optionalUser.isPresent()) {

            User user = optionalUser.get();


            if (updatedUser.getUsername() != null) {
                user.setUsername(updatedUser.getUsername());
            }

            if (updatedUser.getEmail() != null) {
                user.setEmail(updatedUser.getEmail());
            }

            if (updatedUser.getPassword() != null) {
                user.setPassword(updatedUser.getPassword());
            }

            if (updatedUser.getProfilePicture() != null) {
                user.setProfilePicture(updatedUser.getProfilePicture());
            }

            return userRepository.save(user);
        }

        return null;
    }


}
