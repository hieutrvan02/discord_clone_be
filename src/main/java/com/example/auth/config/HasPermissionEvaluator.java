package com.example.auth.config;

import com.example.auth.annotation.HasPermission;
import com.example.auth.entity.Permission;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class HasPermissionEvaluator {

    public boolean evaluate(Authentication authentication, HasPermission hasPermission) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        Set<String> userPermissions = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        Permission[] requiredPermissions = hasPermission.value();
        boolean requireAll = hasPermission.requireAll();

        if (requireAll) {
            // User must have ALL required permissions
            for (Permission permission : requiredPermissions) {
                if (!userPermissions.contains(permission.name())) {
                    return false;
                }
            }
            return true;
        } else {
            // User must have AT LEAST ONE of the required permissions
            for (Permission permission : requiredPermissions) {
                if (userPermissions.contains(permission.name())) {
                    return true;
                }
            }
            return false;
        }
    }

    public void checkPermission(Authentication authentication, HasPermission hasPermission) {
        if (!evaluate(authentication, hasPermission)) {
            throw new AccessDeniedException("Access denied: insufficient permissions");
        }
    }
} 