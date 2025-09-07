package com.example.auth.service;

import com.example.auth.config.SecurityProperties;
import com.example.auth.entity.LoginAttempt;
import com.example.auth.repository.LoginAttemptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimitService {

    private final LoginAttemptRepository loginAttemptRepository;
    private final SecurityProperties securityProperties;

    public boolean isBlocked(String email, String ipAddress) {
        Instant now = Instant.now();
        return !loginAttemptRepository.findActiveBlocksByEmailAndIp(email, ipAddress, now).isEmpty();
    }

    public void recordLoginAttempt(String email, String ipAddress, String userAgent, boolean successful, String failureReason) {
        LoginAttempt attempt = LoginAttempt.builder()
                .email(email)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .successful(successful)
                .failureReason(failureReason)
                .build();

        if (!successful) {
            // Check if we should block this IP/email combination
            Instant windowStart = Instant.now().minusMillis(securityProperties.getRateLimit().getWindowDuration());
            long failedAttempts = loginAttemptRepository.countFailedAttemptsByEmailAndIp(email, ipAddress, windowStart);

            if (failedAttempts >= securityProperties.getRateLimit().getLoginAttempts()) {
                attempt.setBlocked(true);
                attempt.setBlockedUntil(Instant.now().plusMillis(securityProperties.getRateLimit().getBlockDuration()));
                log.warn("Blocked login attempts for email: {} from IP: {} for {} minutes", 
                        email, ipAddress, securityProperties.getRateLimit().getBlockDuration() / 60000);
            }
        }

        loginAttemptRepository.save(attempt);
        
        if (successful) {
            log.info("Successful login for user: {} from IP: {}", email, ipAddress);
        } else {
            log.warn("Failed login attempt for user: {} from IP: {} - Reason: {}", email, ipAddress, failureReason);
        }
    }

    public long getFailedAttemptsCount(String email, String ipAddress) {
        Instant windowStart = Instant.now().minusMillis(securityProperties.getRateLimit().getWindowDuration());
        return loginAttemptRepository.countFailedAttemptsByEmailAndIp(email, ipAddress, windowStart);
    }

    @Scheduled(fixedRate = 3600000) // Run every hour
    @Transactional
    public void cleanupOldAttempts() {
        Instant cutoff = Instant.now().minusMillis(securityProperties.getRateLimit().getWindowDuration() * 2);
        loginAttemptRepository.deleteOldAttempts(cutoff);
        log.info("Cleaned up old login attempts");
    }
} 