package com.example.auth.service;

import com.example.auth.dto.*;
import com.example.auth.entity.Role;
import com.example.auth.entity.User;
import com.example.auth.entity.VerificationToken;
import com.example.auth.repository.UserRepository;
import com.example.auth.repository.VerificationTokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationTokenRepository tokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;
    private final RefreshTokenService refreshTokenService;
    private final RateLimitService rateLimitService;
    private final PasswordValidationService passwordValidationService;

    public AuthenticationResponse register(RegisterRequest request, HttpServletRequest httpRequest) {
        // Validate password
        PasswordValidationService.PasswordValidationResult validation = 
                passwordValidationService.validatePassword(request.getPassword());
        if (!validation.isValid()) {
            throw new IllegalArgumentException("Password validation failed: " + String.join(", ", validation.getErrors()));
        }

        // Check if user already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        var user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .verified(false)
                .build();
        userRepository.save(user);

        String token = UUID.randomUUID().toString();
        var vt = new VerificationToken();
        vt.setToken(token);
        vt.setUser(user);
        vt.setExpiryDate(Instant.now().plus(24, ChronoUnit.HOURS));
        tokenRepository.save(vt);

        log.info("New user registered: {}", request.getEmail());

        return AuthenticationResponse.builder()
                .message("Registration successful! Please check your email to verify your account.")
                .build();
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request, HttpServletRequest httpRequest) {
        String ipAddress = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        // Check if IP/email is blocked
        if (rateLimitService.isBlocked(request.getEmail(), ipAddress)) {
            rateLimitService.recordLoginAttempt(request.getEmail(), ipAddress, userAgent, false, "Account temporarily blocked");
            throw new LockedException("Account temporarily blocked due to too many failed attempts");
        }

        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            var user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (!user.isEnabled()) {
                rateLimitService.recordLoginAttempt(request.getEmail(), ipAddress, userAgent, false, "Account not verified");
                throw new BadCredentialsException("Email not verified");
            }

            // Update last login time
            user.setLastLoginAt(java.time.LocalDateTime.now());
            userRepository.save(user);

            String accessJwt = jwtService.generateAccessToken(user);
            String refreshJwt = jwtService.generateRefreshToken(user);
            
            // Store refresh token in database
            refreshTokenService.createRefreshToken(user, userAgent, ipAddress);

            rateLimitService.recordLoginAttempt(request.getEmail(), ipAddress, userAgent, true, null);

            return AuthenticationResponse.builder()
                    .token(accessJwt)
                    .refreshToken(refreshJwt)
                    .build();

        } catch (BadCredentialsException e) {
            rateLimitService.recordLoginAttempt(request.getEmail(), ipAddress, userAgent, false, "Invalid credentials");
            throw e;
        }
    }

    public AuthenticationResponse refreshToken(RefreshTokenRequest request, HttpServletRequest httpRequest) {
        String refreshToken = request.getRefreshToken();
        String userEmail = jwtService.extractUsername(refreshToken);

        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!jwtService.isRefreshTokenValid(refreshToken, user)) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        // Check if refresh token exists in database and is not revoked
        var storedToken = refreshTokenService.findByToken(refreshToken);
        if (storedToken.isEmpty() || refreshTokenService.isTokenRevoked(storedToken.get()) || 
            refreshTokenService.isTokenExpired(storedToken.get())) {
            throw new BadCredentialsException("Invalid or expired refresh token");
        }

        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);

        // Revoke old refresh token and create new one
        refreshTokenService.revokeToken(refreshToken);
        refreshTokenService.createRefreshToken(user, 
                httpRequest.getHeader("User-Agent"), 
                getClientIpAddress(httpRequest));

        return AuthenticationResponse.builder()
                .token(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    public Optional<User> getUserByEmail(String email) {
        log.debug("Tìm user với email: {}", email);
        return userRepository.findByEmail(email);
    }

    public RequestTokenResponse requestToken(AuthenticationRequest rq, HttpServletRequest httpRequest) {
        String ipAddress = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        // Check if IP/email is blocked
        if (rateLimitService.isBlocked(rq.getEmail(), ipAddress)) {
            rateLimitService.recordLoginAttempt(rq.getEmail(), ipAddress, userAgent, false, "Account temporarily blocked");
            throw new LockedException("Account temporarily blocked due to too many failed attempts");
        }

        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(rq.getEmail(), rq.getPassword())
            );

            var user = userRepository.findByEmail(rq.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (!user.isEnabled()) {
                rateLimitService.recordLoginAttempt(rq.getEmail(), ipAddress, userAgent, false, "Account not verified");
                throw new BadCredentialsException("Email not verified");
            }

            String reqToken = jwtService.generateRequestToken(user);
            rateLimitService.recordLoginAttempt(rq.getEmail(), ipAddress, userAgent, true, null);
            
            return new RequestTokenResponse(reqToken);

        } catch (BadCredentialsException e) {
            rateLimitService.recordLoginAttempt(rq.getEmail(), ipAddress, userAgent, false, "Invalid credentials");
            throw e;
        }
    }

    public AuthenticationResponse exchangeToken(TokenExchangeRequest rq) {
        String requestToken = rq.getRequestToken();

        String email = jwtService.extractUsername(requestToken);

        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!jwtService.isRequestTokenValid(requestToken, user)) {
            throw new BadCredentialsException("Invalid or expired request token");
        }

        String accessJwt = jwtService.generateAccessToken(user);
        String refreshJwt = jwtService.generateRefreshToken(user);

        return AuthenticationResponse.builder()
                .token(accessJwt)
                .refreshToken(refreshJwt)
                .build();
    }

    public void verifyToken(String token) {
        VerificationToken vt = tokenRepository
                .findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        if (vt.getExpiryDate().isBefore(Instant.now())) {
            throw new RuntimeException("Verification token expired");
        }

        User user = vt.getUser();
        user.setVerified(true);
        userRepository.save(user);

        // Delete the token so it can't be reused
        tokenRepository.delete(vt);
        
        log.info("Email verified for user: {}", user.getEmail());
    }

    public void logout(String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0];
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
