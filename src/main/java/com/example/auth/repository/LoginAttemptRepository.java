package com.example.auth.repository;

import com.example.auth.entity.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    @Query("SELECT la FROM LoginAttempt la WHERE la.email = :email AND la.ipAddress = :ipAddress AND la.attemptTime > :since")
    List<LoginAttempt> findRecentAttemptsByEmailAndIp(String email, String ipAddress, Instant since);

    @Query("SELECT COUNT(la) FROM LoginAttempt la WHERE la.email = :email AND la.ipAddress = :ipAddress AND la.successful = false AND la.attemptTime > :since")
    long countFailedAttemptsByEmailAndIp(String email, String ipAddress, Instant since);

    @Query("SELECT la FROM LoginAttempt la WHERE la.email = :email AND la.ipAddress = :ipAddress AND la.blocked = true AND la.blockedUntil > :now")
    List<LoginAttempt> findActiveBlocksByEmailAndIp(String email, String ipAddress, Instant now);

    @Modifying
    @Query("DELETE FROM LoginAttempt la WHERE la.attemptTime < :before")
    void deleteOldAttempts(Instant before);
} 