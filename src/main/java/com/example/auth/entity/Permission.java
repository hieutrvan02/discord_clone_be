package com.example.auth.entity;

public enum Permission {
    // User permissions
    USER_READ,
    USER_CREATE,
    USER_UPDATE,
    USER_DELETE,
    
    // Server permissions
    SERVER_READ,
    SERVER_CREATE,
    SERVER_UPDATE,
    SERVER_DELETE,
    SERVER_MANAGE_MEMBERS,
    
    // Channel permissions
    CHANNEL_READ,
    CHANNEL_CREATE,
    CHANNEL_UPDATE,
    CHANNEL_DELETE,
    
    // Message permissions
    MESSAGE_READ,
    MESSAGE_CREATE,
    MESSAGE_UPDATE,
    MESSAGE_DELETE,
    
    // Admin permissions
    ADMIN_READ,
    ADMIN_CREATE,
    ADMIN_UPDATE,
    ADMIN_DELETE,
    
    // System permissions
    SYSTEM_MANAGE,
    SYSTEM_CONFIG
} 