package com.example.taskapi.service;

import com.example.taskapi.dto.auth.AuthResponse;
import com.example.taskapi.dto.auth.LoginRequest;
import com.example.taskapi.security.CurrentUser;

public interface SessionService {

    AuthResponse login(LoginRequest request);

    void logout(String token);

    CurrentUser resolve(String token);
}
