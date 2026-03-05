package com.example.taskapi.controller;

import com.example.taskapi.dto.auth.AuthResponse;
import com.example.taskapi.dto.auth.LoginRequest;
import com.example.taskapi.dto.auth.MessageResponse;
import com.example.taskapi.security.CurrentUser;
import com.example.taskapi.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SessionService sessionService;

    public AuthController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(sessionService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(Authentication authentication) {
        CurrentUser currentUser = (CurrentUser) authentication.getPrincipal();
        sessionService.logout(currentUser.getToken());
        return ResponseEntity.ok(new MessageResponse("Logout successful"));
    }
}
