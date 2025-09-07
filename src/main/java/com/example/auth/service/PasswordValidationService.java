package com.example.auth.service;

import com.example.auth.config.SecurityProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PasswordValidationService {

    private final SecurityProperties securityProperties;

    public PasswordValidationResult validatePassword(String password) {
        List<String> errors = new ArrayList<>();

        if (password == null || password.length() < securityProperties.getPassword().getMinLength()) {
            errors.add("Password must be at least " + securityProperties.getPassword().getMinLength() + " characters long");
        }

        if (securityProperties.getPassword().isRequireUppercase() && !password.matches(".*[A-Z].*")) {
            errors.add("Password must contain at least one uppercase letter");
        }

        if (securityProperties.getPassword().isRequireLowercase() && !password.matches(".*[a-z].*")) {
            errors.add("Password must contain at least one lowercase letter");
        }

        if (securityProperties.getPassword().isRequireDigit() && !password.matches(".*\\d.*")) {
            errors.add("Password must contain at least one digit");
        }

        if (securityProperties.getPassword().isRequireSpecial() && !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            errors.add("Password must contain at least one special character");
        }

        return new PasswordValidationResult(errors.isEmpty(), errors);
    }

    public static class PasswordValidationResult {
        private final boolean valid;
        private final List<String> errors;

        public PasswordValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors;
        }

        public boolean isValid() {
            return valid;
        }

        public List<String> getErrors() {
            return errors;
        }
    }
} 