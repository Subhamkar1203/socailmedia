package com.socialmedia.controller;

import com.socialmedia.dto.UpdateProfileRequest;
import com.socialmedia.entity.User;
import com.socialmedia.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{userID}")
    public ResponseEntity<?> getUserById(@PathVariable Integer userID) {
        User user = userService.getUserById(userID);
        if (user == null) {
            return ResponseEntity.status(404).body("User not found!");
        }
        return ResponseEntity.ok(user);
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchUsers(@RequestParam String username) {
        List<User> users = userService.searchUsers(username);
        if (users.isEmpty()) {
            return ResponseEntity.status(404).body("No users found!");
        }
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{userID}")
    public ResponseEntity<String> updateProfile(
            @PathVariable Integer userID,
            @RequestBody UpdateProfileRequest request) {
        String result = userService.updateProfile(userID, request);
        if (result.equals("User not found!")) {
            return ResponseEntity.status(404).body(result);
        }
        return ResponseEntity.ok(result);
    }
}
