package com.example.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    private Password password = new Password();
    private RateLimit rateLimit = new RateLimit();
    private Session session = new Session();

    @Data
    public static class Password {
        private int minLength = 8;
        private boolean requireUppercase = true;
        private boolean requireLowercase = true;
        private boolean requireDigit = true;
        private boolean requireSpecial = true;
    }

    @Data
    public static class RateLimit {
        private int loginAttempts = 5;
        private long windowDuration = 900000; // 15 minutes
        private long blockDuration = 1800000; // 30 minutes
    }

    @Data
    public static class Session {
        private int maxConcurrent = 3;
        private long timeout = 3600000; // 1 hour
    }
} 