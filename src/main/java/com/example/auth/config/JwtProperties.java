package com.example.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secretKey;
    private long accessTokenValidity = 900000; // 15 minutes
    private long refreshTokenValidity = 604800000; // 7 days
    private long requestTokenValidity = 86400000; // 24 hours
} 