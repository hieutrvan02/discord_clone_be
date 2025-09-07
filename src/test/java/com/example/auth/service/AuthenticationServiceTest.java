package com.example.auth.service;

import com.example.auth.dto.AuthenticationRequest;
import com.example.auth.dto.AuthenticationResponse;
import com.example.auth.dto.RegisterRequest;
import com.example.auth.entity.User;
import com.example.auth.repository.UserRepository;
import com.example.auth.repository.VerificationTokenRepository;
import com.example.auth.service.AuthenticationService;
import com.example.auth.service.JwtService;
import com.example.auth.service.PasswordValidationService;
import com.example.auth.service.RefreshTokenService;
import com.example.auth.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private PasswordValidationService passwordValidationService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private RateLimitService rateLimitService;

    @Mock
    private VerificationTokenRepository verificationTokenRepository;

    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private AuthenticationService authenticationService;

    private RegisterRequest registerRequest;
    private AuthenticationRequest authRequest;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("Password123!")
                .build();

        authRequest = AuthenticationRequest.builder()
                .email("john.doe@example.com")
                .password("Password123!")
                .build();
    }

    @Test
    void testRegister_Success() {
        // Given
        PasswordValidationService.PasswordValidationResult validationResult = 
            new PasswordValidationService.PasswordValidationResult(true, new java.util.ArrayList<>());
        
        when(userRepository.findByEmail(registerRequest.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(new User());
        when(passwordValidationService.validatePassword(registerRequest.getPassword())).thenReturn(validationResult);
        when(verificationTokenRepository.save(any())).thenReturn(null);

        // When
        AuthenticationResponse response = authenticationService.register(registerRequest, httpServletRequest);

        // Then
        assertNotNull(response);
        assertEquals("Registration successful! Please check your email to verify your account.", response.getMessage());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegister_UserAlreadyExists() {
        // Given
        User existingUser = new User();
        PasswordValidationService.PasswordValidationResult validationResult = 
            new PasswordValidationService.PasswordValidationResult(true, new java.util.ArrayList<>());
        
        when(userRepository.findByEmail(registerRequest.getEmail())).thenReturn(Optional.of(existingUser));
        when(passwordValidationService.validatePassword(registerRequest.getPassword())).thenReturn(validationResult);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            authenticationService.register(registerRequest, httpServletRequest);
        });
    }

    @Test
    void testRegister_InvalidPassword() {
        // Given
        PasswordValidationService.PasswordValidationResult validationResult = 
            new PasswordValidationService.PasswordValidationResult(false, java.util.List.of("Password too weak"));
        when(passwordValidationService.validatePassword(registerRequest.getPassword())).thenReturn(validationResult);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            authenticationService.register(registerRequest, httpServletRequest);
        });
    }

    @Test
    void testAuthenticate_Success() {
        // Given
        User user = new User();
        user.setEmail(authRequest.getEmail());
        user.setEnabled(true);
        
        when(userRepository.findByEmail(authRequest.getEmail())).thenReturn(Optional.of(user));
        when(rateLimitService.isBlocked(any(String.class), any(String.class))).thenReturn(false);
        when(jwtService.generateAccessToken(user)).thenReturn("accessToken");
        when(jwtService.generateRefreshToken(user)).thenReturn("refreshToken");
        doNothing().when(refreshTokenService).createRefreshToken(any(User.class), any(String.class), any(String.class));

        // When
        AuthenticationResponse response = authenticationService.authenticate(authRequest, httpServletRequest);

        // Then
        assertNotNull(response);
        assertEquals("accessToken", response.getToken());
        assertEquals("refreshToken", response.getRefreshToken());
        verify(authenticationManager).authenticate(any());
    }

    @Test
    void testAuthenticate_UserNotFound() {
        // Given
        when(userRepository.findByEmail(authRequest.getEmail())).thenReturn(Optional.empty());
        when(rateLimitService.isBlocked(any(String.class), any(String.class))).thenReturn(false);

        // When & Then
        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class, () -> {
            authenticationService.authenticate(authRequest, httpServletRequest);
        });
    }

    @Test
    void testAuthenticate_AccountBlocked() {
        // Given
        when(rateLimitService.isBlocked(any(String.class), any(String.class))).thenReturn(true);

        // When & Then
        assertThrows(org.springframework.security.authentication.LockedException.class, () -> {
            authenticationService.authenticate(authRequest, httpServletRequest);
        });
    }
}
