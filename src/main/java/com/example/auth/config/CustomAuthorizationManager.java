package com.example.auth.config;

import com.example.auth.entity.Permission;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class CustomAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authentication, RequestAuthorizationContext object) {
        Authentication auth = authentication.get();
        
        if (auth == null || !auth.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }

        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        
        // Check for admin role first
        boolean isAdmin = authorities.stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN") || 
                                     authority.getAuthority().equals("ROLE_SUPER_ADMIN"));
        
        if (isAdmin) {
            return new AuthorizationDecision(true);
        }

        // Check for specific permissions
        String requestURI = object.getRequest().getRequestURI();
        String method = object.getRequest().getMethod();
        
        // Map request to required permissions
        Permission requiredPermission = mapRequestToPermission(requestURI, method);
        
        if (requiredPermission != null) {
            boolean hasPermission = authorities.stream()
                    .anyMatch(authority -> authority.getAuthority().equals(requiredPermission.name()));
            
            return new AuthorizationDecision(hasPermission);
        }

        // If no specific permission mapping, check if user has basic access
        boolean hasBasicAccess = authorities.stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_USER") || 
                                     authority.getAuthority().equals("ROLE_MODERATOR"));
        
        return new AuthorizationDecision(hasBasicAccess);
    }

    private Permission mapRequestToPermission(String requestURI, String method) {
        if (requestURI.startsWith("/api/servers")) {
            switch (method) {
                case "GET":
                    return Permission.SERVER_READ;
                case "POST":
                    return Permission.SERVER_CREATE;
                case "PUT":
                case "PATCH":
                    return Permission.SERVER_UPDATE;
                case "DELETE":
                    return Permission.SERVER_DELETE;
            }
        }
        
        if (requestURI.startsWith("/api/users")) {
            switch (method) {
                case "GET":
                    return Permission.USER_READ;
                case "POST":
                    return Permission.USER_CREATE;
                case "PUT":
                case "PATCH":
                    return Permission.USER_UPDATE;
                case "DELETE":
                    return Permission.USER_DELETE;
            }
        }
        
        if (requestURI.startsWith("/api/channels")) {
            switch (method) {
                case "GET":
                    return Permission.CHANNEL_READ;
                case "POST":
                    return Permission.CHANNEL_CREATE;
                case "PUT":
                case "PATCH":
                    return Permission.CHANNEL_UPDATE;
                case "DELETE":
                    return Permission.CHANNEL_DELETE;
            }
        }
        
        if (requestURI.startsWith("/api/messages")) {
            switch (method) {
                case "GET":
                    return Permission.MESSAGE_READ;
                case "POST":
                    return Permission.MESSAGE_CREATE;
                case "PUT":
                case "PATCH":
                    return Permission.MESSAGE_UPDATE;
                case "DELETE":
                    return Permission.MESSAGE_DELETE;
            }
        }
        
        if (requestURI.startsWith("/api/admin")) {
            switch (method) {
                case "GET":
                    return Permission.ADMIN_READ;
                case "POST":
                    return Permission.ADMIN_CREATE;
                case "PUT":
                case "PATCH":
                    return Permission.ADMIN_UPDATE;
                case "DELETE":
                    return Permission.ADMIN_DELETE;
            }
        }
        
        return null;
    }
} 