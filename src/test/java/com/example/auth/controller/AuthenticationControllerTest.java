package com.example.auth.controller;

import com.example.auth.dto.AuthenticationRequest;
import com.example.auth.dto.AuthenticationResponse;
import com.example.auth.dto.RegisterRequest;
import com.example.auth.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private com.example.auth.controller.AuthenticationController authenticationController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authenticationController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testRegister_Success() throws Exception {
        // Given
        RegisterRequest registerRequest = RegisterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("Password123!")
                .build();

        AuthenticationResponse authResponse = AuthenticationResponse.builder()
                .message("Registration successful! Please check your email to verify your account.")
                .build();

        when(authenticationService.register(any(RegisterRequest.class), any())).thenReturn(authResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Registration successful! Please check your email to verify your account."));
    }

    @Test
    void testRegister_InvalidRequest() throws Exception {
        // Given
        RegisterRequest invalidRequest = RegisterRequest.builder()
                .firstName("")
                .lastName("")
                .email("invalid-email")
                .password("weak")
                .build();

        when(authenticationService.register(any(RegisterRequest.class), any()))
                .thenThrow(new IllegalArgumentException("Invalid request"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid request"));
    }

    @Test
    void testAuthenticate_Success() throws Exception {
        // Given
        AuthenticationRequest authRequest = AuthenticationRequest.builder()
                .email("john.doe@example.com")
                .password("Password123!")
                .build();

        AuthenticationResponse authResponse = AuthenticationResponse.builder()
                .token("accessToken")
                .refreshToken("refreshToken")
                .message("Authentication successful")
                .build();

        when(authenticationService.authenticate(any(AuthenticationRequest.class), any())).thenReturn(authResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("accessToken"))
                .andExpect(jsonPath("$.refreshToken").value("refreshToken"));
    }

    @Test
    void testAuthenticate_InvalidCredentials() throws Exception {
        // Given
        AuthenticationRequest authRequest = AuthenticationRequest.builder()
                .email("john.doe@example.com")
                .password("wrongpassword")
                .build();

        when(authenticationService.authenticate(any(AuthenticationRequest.class), any()))
                .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid credentials"));
    }

    @Test
    void testRefreshToken_Success() throws Exception {
        // Given
        String refreshToken = "refreshToken";
        AuthenticationResponse authResponse = AuthenticationResponse.builder()
                .token("newAccessToken")
                .refreshToken("newRefreshToken")
                .message("Token refreshed successfully")
                .build();

        when(authenticationService.refreshToken(any(), any())).thenReturn(authResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + refreshToken + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("newAccessToken"))
                .andExpect(jsonPath("$.refreshToken").value("newRefreshToken"));
    }
}
