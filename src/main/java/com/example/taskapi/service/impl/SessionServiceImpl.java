package com.example.taskapi.service.impl;

import com.example.taskapi.config.SessionProperties;
import com.example.taskapi.dto.auth.AuthResponse;
import com.example.taskapi.dto.auth.LoginRequest;
import com.example.taskapi.entity.User;
import com.example.taskapi.entity.UserSession;
import com.example.taskapi.exception.UnauthorizedException;
import com.example.taskapi.repository.UserRepository;
import com.example.taskapi.repository.UserSessionRepository;
import com.example.taskapi.security.CurrentUser;
import com.example.taskapi.service.SessionService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.HexFormat;

@Service
public class SessionServiceImpl implements SessionService {

    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionProperties sessionProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public SessionServiceImpl(
            UserRepository userRepository,
            UserSessionRepository userSessionRepository,
            PasswordEncoder passwordEncoder,
            SessionProperties sessionProperties
    ) {
        this.userRepository = userRepository;
        this.userSessionRepository = userSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionProperties = sessionProperties;
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        userSessionRepository.deleteByActiveFalseOrExpiresAtBefore(OffsetDateTime.now());

        UserSession session = new UserSession();
        session.setUser(user);
        session.setToken(generateToken());
        session.setActive(true);
        session.setExpiresAt(OffsetDateTime.now().plusHours(sessionProperties.getTimeoutHours()));

        userSessionRepository.save(session);

        return new AuthResponse(session.getToken(), user.getId(), user.getUsername(), user.getRole());
    }

    @Override
    @Transactional
    public void logout(String token) {
        UserSession session = userSessionRepository.findByTokenAndActiveTrue(token)
                .orElseThrow(() -> new UnauthorizedException("Session is invalid or already logged out"));
        session.setActive(false);
        userSessionRepository.save(session);
    }

    @Override
    @Transactional(readOnly = true)
    public CurrentUser resolve(String token) {
        UserSession session = userSessionRepository.findByTokenAndActiveTrue(token)
                .orElseThrow(() -> new UnauthorizedException("Authentication token is invalid"));

        if (session.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new UnauthorizedException("Authentication token has expired");
        }

        User user = session.getUser();
        return new CurrentUser(user.getId(), user.getUsername(), user.getRole(), session.getToken());
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
