package com.service;

import com.config.JwtProperties;
import com.entity.RefreshToken;
import com.entity.User;
import com.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public void createRefreshToken(User user, String userAgent, String ipAddress) {
        // Revoke old active tokens if exceeding max concurrent sessions (optional: could be enforced here)
        // For now, we simply create a new token record
        String token = UUID.randomUUID().toString();
        Instant expiry = Instant.now().plusMillis(jwtProperties.getRefreshTokenValidity());

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(token)
                .expiryDate(expiry)
                .revoked(false)
                .userAgent(userAgent == null ? "unknown" : userAgent)
                .ipAddress(ipAddress == null ? "unknown" : ipAddress)
                .build();

        refreshTokenRepository.save(refreshToken);
        log.debug("Created refresh token for user {} expiring at {}", user.getEmail(), expiry);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public boolean isTokenRevoked(RefreshToken token) {
        return token.isRevoked();
    }

    public boolean isTokenExpired(RefreshToken token) {
        return token.getExpiryDate().isBefore(Instant.now());
    }

    @Transactional
    public void revokeToken(String token) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByToken(token);
        tokenOpt.ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
            log.debug("Revoked refresh token: {}", token);
        });
    }

    @Transactional
    public void purgeExpiredTokens() {
        refreshTokenRepository.deleteExpiredTokens(Instant.now());
    }
}



