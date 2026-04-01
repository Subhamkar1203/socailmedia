package com.socialmedia.service;

import com.socialmedia.dto.LoginRequest;
import com.socialmedia.dto.RegisterRequest;

public interface AuthService {

    String register(RegisterRequest request);

    String login(LoginRequest request);
}