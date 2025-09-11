# Security Upgrades for Authentication & Authorization System

## Overview
This document outlines the comprehensive security upgrades implemented to enhance the authentication and authorization system.

## 🔐 Security Improvements

### 1. **JWT Security Enhancements**
- **Externalized Configuration**: Moved JWT secret key and token validity settings to `application.yml`
- **Refresh Token Support**: Added refresh token functionality with database storage
- **Token Revocation**: Implemented token blacklisting through database tracking
- **Enhanced Token Validation**: Added specific validation for different token types (access, refresh, request)
- **Better Error Handling**: Improved JWT exception handling with proper logging

### 2. **Rate Limiting & Brute Force Protection**
- **Login Attempt Tracking**: Monitor failed login attempts by IP and email
- **Automatic Blocking**: Block accounts after 5 failed attempts for 30 minutes
- **Configurable Limits**: Rate limiting settings externalized in configuration
- **IP Address Detection**: Proper handling of X-Forwarded-For and X-Real-IP headers

### 3. **Password Security**
- **Complexity Validation**: Enforce password requirements (length, uppercase, lowercase, digits, special chars)
- **Configurable Rules**: Password policy settings in configuration
- **Validation Service**: Dedicated service for password validation

### 4. **Session Management**
- **Concurrent Session Control**: Limit users to 3 concurrent sessions
- **Session Timeout**: Configurable session timeout (1 hour default)
- **Automatic Cleanup**: Scheduled cleanup of expired tokens and login attempts

### 5. **Audit Logging**
- **Comprehensive Logging**: Detailed logging for all authentication events
- **Security Events**: Track successful/failed logins, token operations, and security violations
- **Structured Logging**: Consistent log format with appropriate log levels

### 6. **Error Handling & Security**
- **Generic Error Messages**: Prevent information leakage in error responses
- **Proper HTTP Status Codes**: Use appropriate status codes (401, 403, 423, etc.)
- **Global Exception Handler**: Centralized exception handling with security considerations

## 🏗️ New Components

### Entities
- `RefreshToken`: Store refresh tokens with metadata
- `LoginAttempt`: Track login attempts for rate limiting

### Services
- `RefreshTokenService`: Manage refresh token lifecycle
- `RateLimitService`: Handle rate limiting and blocking
- `PasswordValidationService`: Validate password complexity

### Configuration
- `JwtProperties`: JWT configuration properties
- `SecurityProperties`: Security settings configuration

### Repositories
- `RefreshTokenRepository`: Database operations for refresh tokens
- `LoginAttemptRepository`: Database operations for login attempts

## 📋 New API Endpoints

### Authentication
- `POST /api/v1/auth/refresh` - Refresh access token
- `POST /api/v1/auth/logout` - Logout and revoke refresh token

### Enhanced Existing Endpoints
- All authentication endpoints now include rate limiting
- Registration includes password validation
- Login returns both access and refresh tokens

## ⚙️ Configuration

### JWT Settings (`jwt.*`)
```yaml
jwt:
  secret-key: ${JWT_SECRET_KEY:default-key}
  access-token-validity: 900000      # 15 minutes
  refresh-token-validity: 604800000  # 7 days
  request-token-validity: 86400000   # 24 hours
```

### Security Settings (`security.*`)
```yaml
security:
  password:
    min-length: 8
    require-uppercase: true
    require-lowercase: true
    require-digit: true
    require-special: true
  rate-limit:
    login-attempts: 5
    window-duration: 900000    # 15 minutes
    block-duration: 1800000    # 30 minutes
  session:
    max-concurrent: 3
    timeout: 3600000           # 1 hour
```

## 🔄 Scheduled Tasks

### Automatic Cleanup
- **Expired Tokens**: Clean up expired refresh tokens every hour
- **Old Login Attempts**: Remove old login attempt records every hour

## 🛡️ Security Best Practices Implemented

1. **Defense in Depth**: Multiple layers of security controls
2. **Principle of Least Privilege**: Minimal required permissions
3. **Fail Securely**: Secure default configurations
4. **Audit Trail**: Comprehensive logging of security events
5. **Input Validation**: Validate all user inputs
6. **Error Handling**: Secure error messages without information leakage
7. **Session Management**: Proper session lifecycle management
8. **Rate Limiting**: Protection against brute force attacks

## 🚀 Usage Examples

### Login Flow
```bash
# 1. Authenticate
POST /api/v1/auth/authenticate
{
  "email": "user@example.com",
  "password": "SecurePass123!"
}

# Response includes both tokens
{
  "token": "access_token_here",
  "refreshToken": "refresh_token_here"
}

# 2. Use access token for API calls
Authorization: Bearer access_token_here

# 3. Refresh when access token expires
POST /api/v1/auth/refresh
{
  "refreshToken": "refresh_token_here"
}

# 4. Logout
POST /api/v1/auth/logout
{
  "refreshToken": "refresh_token_here"
}
```

### Password Requirements
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one digit
- At least one special character

## 🔧 Environment Variables

Set these environment variables for production:

```bash
JWT_SECRET_KEY=your-secure-secret-key-here
```

## 📊 Monitoring & Alerts

The system now provides comprehensive monitoring capabilities:

- Failed login attempts
- Account lockouts
- Token operations
- Security violations
- Rate limiting events

All events are logged with appropriate log levels for monitoring and alerting systems. 