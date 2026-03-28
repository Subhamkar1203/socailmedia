package com.socialmedia.service;

import com.socialmedia.dto.LoginRequest;
import com.socialmedia.dto.RegisterRequest;
import com.socialmedia.entity.User;
import com.socialmedia.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

public interface AuthService {

    String register(RegisterRequest request);

    String login(LoginRequest request);

    @Service
    class AuthServiceImpl implements AuthService {

        private final UserRepository userRepository;


        public AuthServiceImpl(UserRepository userRepository) {
            this.userRepository = userRepository;
        }


        @Override
        public String register(RegisterRequest request) {

            Optional<User> existingUser = userRepository.findByEmail(request.getEmail());

            if (existingUser.isPresent()) {
                return "Email already exists!";
            }
            Integer maxId = userRepository.findMaxUserId();
            Integer newId = (maxId == null) ? 1 : maxId + 1;
            User user = new User();
            user.setUserID(newId);
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword(request.getPassword());
            user.setProfilePicture(request.getProfilePicture());

            userRepository.save(user);

            return "User registered successfully!";
        }


        @Override
        public String login(LoginRequest request) {

            Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());

            if (optionalUser.isEmpty()) {
                return "User not found!";
            }

            User user = optionalUser.get();

            if (user.getPassword().equals(request.getPassword())) {
                return "Login successful! Welcome " + user.getUsername();
            } else {
                return "Wrong password!";
            }
        }
    }
}