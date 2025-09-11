package com.config;

import com.annotation.HasPermission;
import com.entity.Permission;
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
            for (Permission permission : requiredPermissions) {
                if (!userPermissions.contains(permission.name())) {
                    return false;
                }
            }
            return true;
        } else {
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