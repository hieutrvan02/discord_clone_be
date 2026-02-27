package com.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "login_attempts")
public class LoginAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String ipAddress;

    @Column(nullable = false)
    private String userAgent;

    @Column(nullable = false)
    private boolean successful;

    @Column(nullable = false)
    private Instant attemptTime;

    @Column
    private String failureReason;

    @Column(nullable = false)
    private boolean blocked = false;

    @Column
    private Instant blockedUntil;

    @PrePersist
    protected void onCreate() {
        if (attemptTime == null) {
            attemptTime = Instant.now();
        }
    }
} 
