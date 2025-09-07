package com.example.auth.service;

import com.example.auth.config.SecurityProperties;
import com.example.auth.service.PasswordValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordValidationServiceTest {

    @Mock
    private SecurityProperties securityProperties;

    @Mock
    private SecurityProperties.Password passwordConfig;

    @InjectMocks
    private PasswordValidationService passwordValidationService;

    @BeforeEach
    void setUp() {
        // Set up mock configuration
        when(securityProperties.getPassword()).thenReturn(passwordConfig);
        when(passwordConfig.getMinLength()).thenReturn(8);
        when(passwordConfig.isRequireUppercase()).thenReturn(true);
        when(passwordConfig.isRequireLowercase()).thenReturn(true);
        when(passwordConfig.isRequireDigit()).thenReturn(true);
        when(passwordConfig.isRequireSpecial()).thenReturn(true);
    }

    @Test
    void testValidatePassword_ValidPassword() {
        // Given
        String validPassword = "Password123!";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(validPassword);

        // Then
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void testValidatePassword_TooShort() {
        // Given
        String shortPassword = "Pass1!";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(shortPassword);

        // Then
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("at least 8 characters")));
    }

    @Test
    void testValidatePassword_NoUppercase() {
        // Given
        String passwordWithoutUppercase = "password123!";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(passwordWithoutUppercase);

        // Then
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("uppercase")));
    }

    @Test
    void testValidatePassword_NoLowercase() {
        // Given
        String passwordWithoutLowercase = "PASSWORD123!";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(passwordWithoutLowercase);

        // Then
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("lowercase")));
    }

    @Test
    void testValidatePassword_NoDigit() {
        // Given
        String passwordWithoutDigit = "Password!@#";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(passwordWithoutDigit);

        // Then
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("digit")));
    }

    @Test
    void testValidatePassword_NoSpecialCharacter() {
        // Given
        String passwordWithoutSpecial = "Password123";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(passwordWithoutSpecial);

        // Then
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("special")));
    }

    @Test
    void testValidatePassword_EmptyPassword() {
        // Given
        String emptyPassword = "";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(emptyPassword);

        // Then
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("at least 8 characters")));
    }

    @Test
    void testValidatePassword_NullPassword() {
        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(null);

        // Then
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("at least 8 characters")));
    }

    @Test
    void testValidatePassword_WithCustomRules() {
        // Given
        when(passwordConfig.getMinLength()).thenReturn(6);
        when(passwordConfig.isRequireSpecial()).thenReturn(false);
        String password = "Pass12";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(password);

        // Then
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void testValidatePassword_MultipleErrors() {
        // Given
        String badPassword = "abc";

        // When
        PasswordValidationService.PasswordValidationResult result = passwordValidationService.validatePassword(badPassword);

        // Then
        assertFalse(result.isValid());
        assertTrue(result.getErrors().size() > 1);
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("at least 8 characters")));
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("uppercase")));
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("digit")));
        assertTrue(result.getErrors().stream().anyMatch(error -> error.contains("special")));
    }
}
