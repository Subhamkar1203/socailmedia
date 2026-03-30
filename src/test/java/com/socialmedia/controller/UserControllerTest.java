package com.socialmedia.controller;

import com.socialmedia.dto.UpdateProfileRequest;
import com.socialmedia.dto.UserResponseDTO;
import com.socialmedia.entity.User;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;


    @Test
    public void testGetAllUsers() {
        User user1 = new User();
        user1.setUserID(1);
        user1.setUsername("john");
        user1.setEmail("john@gmail.com");

        User user2 = new User();
        user2.setUserID(2);
        user2.setUsername("jane");
        user2.setEmail("jane@gmail.com");

        when(userRepository.findAll())
                .thenReturn(List.of(user1, user2));

        List<UserResponseDTO> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("john", result.get(0).getUsername());
        assertEquals("jane", result.get(1).getUsername());
    }


    @Test
    public void testGetUserByIdFound() {
        User user = new User();
        user.setUserID(1);
        user.setUsername("john");
        user.setEmail("john@gmail.com");

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        UserResponseDTO result = userService.getUserById(1);

        assertNotNull(result);
        assertEquals("john", result.getUsername());
        assertEquals("john@gmail.com", result.getEmail());
    }


    @Test
    public void testGetUserByIdNotFound() {
        when(userRepository.findById(99))
                .thenReturn(Optional.empty());

        UserResponseDTO result = userService.getUserById(99);

        assertNull(result);
    }


    @Test
    public void testSearchUserFound() {
        User user = new User();
        user.setUserID(1);
        user.setUsername("john");
        user.setEmail("john@gmail.com");

        when(userRepository.findByUsernameIgnoreCase("john"))
                .thenReturn(Optional.of(user));

        List<UserResponseDTO> result = userService.searchUsers("john");

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("john", result.get(0).getUsername());
    }


    @Test
    public void testSearchUserNotFound() {
        when(userRepository.findByUsernameIgnoreCase("unknown"))
                .thenReturn(Optional.empty());

        List<UserResponseDTO> result = userService.searchUsers("unknown");

        assertTrue(result.isEmpty());
    }


    @Test
    public void testUpdateProfileSuccess() {
        User user = new User();
        user.setUserID(1);
        user.setUsername("john");

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setUsername("john_updated");
        request.setProfilePicture(null);

        String result = userService.updateProfile(1, request);

        assertEquals("Profile updated successfully!", result);
    }


    @Test
    public void testUpdateProfileNotFound() {
        when(userRepository.findById(99))
                .thenReturn(Optional.empty());

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setUsername("john_updated");

        String result = userService.updateProfile(99, request);

        assertEquals("User not found!", result);
    }
}
