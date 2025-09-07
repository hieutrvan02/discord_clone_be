package com.example.auth.service;

import com.example.auth.entity.User;
import com.example.auth.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JwtServiceTest {

    @Mock
    private com.example.auth.config.JwtProperties jwtProperties;

    @InjectMocks
    private JwtService jwtService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1)
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .password("password")
                .build();

        // Set the JWT properties for testing
        when(jwtProperties.getAccessTokenValidity()).thenReturn(900000L);
        when(jwtProperties.getRefreshTokenValidity()).thenReturn(604800000L);
        when(jwtProperties.getRequestTokenValidity()).thenReturn(86400000L);
        when(jwtProperties.getSecretKey()).thenReturn("k/Z2oG6r1dzG0p1ePz7zC7Vd5m2q9HkKQq1f4b8y0xE=");
    }

    @Test
    void testGenerateAccessToken() {
        // When
        String token = jwtService.generateAccessToken(testUser);

        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.contains(".")); // JWT has 3 parts separated by dots
    }

    @Test
    void testGenerateRefreshToken() {
        // When
        String refreshToken = jwtService.generateRefreshToken(testUser);

        // Then
        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
        assertTrue(refreshToken.contains("."));
    }

    @Test
    void testGenerateRequestToken() {
        // When
        String requestToken = jwtService.generateRequestToken(testUser);

        // Then
        assertNotNull(requestToken);
        assertFalse(requestToken.isEmpty());
        assertTrue(requestToken.contains("."));
    }

    @Test
    void testExtractUsername() {
        // Given
        String token = jwtService.generateAccessToken(testUser);

        // When
        String username = jwtService.extractUsername(token);

        // Then
        assertEquals(testUser.getEmail(), username);
    }

    @Test
    void testIsTokenValid() {
        // Given
        String token = jwtService.generateAccessToken(testUser);

        // When
        boolean isValid = jwtService.isTokenValid(token, testUser);

        // Then
        assertTrue(isValid);
    }

    @Test
    void testIsTokenValid_WithWrongUser() {
        // Given
        String token = jwtService.generateAccessToken(testUser);
        User wrongUser = User.builder()
                .id(2)
                .email("wrong@example.com")
                .build();

        // When
        boolean isValid = jwtService.isTokenValid(token, wrongUser);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testIsAccessTokenValid() {
        // Given
        String token = jwtService.generateAccessToken(testUser);

        // When
        boolean isValid = jwtService.isAccessTokenValid(token, testUser);

        // Then
        assertTrue(isValid);
    }

    @Test
    void testIsRefreshTokenValid() {
        // Given
        String token = jwtService.generateRefreshToken(testUser);

        // When
        boolean isValid = jwtService.isRefreshTokenValid(token, testUser);

        // Then
        assertTrue(isValid);
    }

    @Test
    void testIsRequestTokenValid() {
        // Given
        String token = jwtService.generateRequestToken(testUser);

        // When
        boolean isValid = jwtService.isRequestTokenValid(token, testUser);

        // Then
        assertTrue(isValid);
    }
}
