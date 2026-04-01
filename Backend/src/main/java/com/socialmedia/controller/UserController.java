package com.socialmedia.controller;

import com.socialmedia.dto.UpdateProfileRequest;
import com.socialmedia.dto.UserResponseDTO;
import com.socialmedia.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{userID}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Integer userID) {

        UserResponseDTO user = userService.getUserById(userID);

        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search/{username}")
    public ResponseEntity<List<UserResponseDTO>> searchUsers(@PathVariable String username) {

        List<UserResponseDTO> users = userService.searchUsers(username);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{userID}")
    public ResponseEntity<String> updateUser(
            @PathVariable Integer userID,
            @RequestBody UpdateProfileRequest request) {

        String response = userService.updateProfile(userID, request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/sorted")
    public ResponseEntity<List<UserResponseDTO>> getUsersSortedByUsername() {
        List<UserResponseDTO> users = userService.getUsersSortedByUsername();
        return ResponseEntity.ok(users);
    }
    @GetMapping("/count")
    public ResponseEntity<Long> getUserCount() {
        return ResponseEntity.ok(userService.getUserCount());
    }
}