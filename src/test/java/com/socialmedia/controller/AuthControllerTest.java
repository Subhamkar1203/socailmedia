package com.socialmedia.controller;

import com.socialmedia.dto.LoginRequest;
import com.socialmedia.dto.RegisterRequest;
import com.socialmedia.entity.User;
import com.socialmedia.repository.UserRepository;
import com.socialmedia.service.AuthService;
import com.socialmedia.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthServiceImpl authService;


    @Test
    public void testRegisterSuccess() {
        when(userRepository.findByEmail("john@gmail.com"))
                .thenReturn(Optional.empty());

        when(userRepository.findMaxUserId())
                .thenReturn(5);

        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");
        request.setEmail("john@gmail.com");
        request.setPassword("1234");

        String result = authService.register(request);

        assertEquals("User registered successfully!", result);
    }


    @Test
    public void testRegisterEmailExists() {
        User existingUser = new User();
        existingUser.setEmail("john@gmail.com");

        when(userRepository.findByEmail("john@gmail.com"))
                .thenReturn(Optional.of(existingUser));

        RegisterRequest request = new RegisterRequest();
        request.setUsername("john");
        request.setEmail("john@gmail.com");
        request.setPassword("1234");

        String result = authService.register(request);

        assertEquals("Email already exists!", result);
    }


    @Test
    public void testLoginSuccess() {
        User user = new User();
        user.setUsername("john");
        user.setEmail("john@gmail.com");
        user.setPassword("1234");

        when(userRepository.findByEmail("john@gmail.com"))
                .thenReturn(Optional.of(user));

        LoginRequest request = new LoginRequest();
        request.setEmail("john@gmail.com");
        request.setPassword("1234");

        String result = authService.login(request);

        assertEquals("Login successful! Welcome john", result);
    }


    @Test
    public void testLoginWrongPassword() {
        User user = new User();
        user.setUsername("john");
        user.setEmail("john@gmail.com");
        user.setPassword("1234");

        when(userRepository.findByEmail("john@gmail.com"))
                .thenReturn(Optional.of(user));

        LoginRequest request = new LoginRequest();
        request.setEmail("john@gmail.com");
        request.setPassword("wrongpassword");

        String result = authService.login(request);

        assertEquals("Wrong password!", result);
    }


    @Test
    public void testLoginUserNotFound() {
        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@gmail.com");
        request.setPassword("1234");

        String result = authService.login(request);

        assertEquals("User not found!", result);
    }
}
