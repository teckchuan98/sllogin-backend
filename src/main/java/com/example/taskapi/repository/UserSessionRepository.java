package com.example.taskapi.repository;

import com.example.taskapi.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByTokenAndActiveTrue(String token);

    long deleteByActiveFalseOrExpiresAtBefore(OffsetDateTime cutoff);
}
