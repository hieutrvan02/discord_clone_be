package com.example.auth.config;

import com.example.auth.annotation.HasPermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class HasPermissionAspect {

    private final HasPermissionEvaluator evaluator;

    @Before("@annotation(hasPermission)")
    public void checkPermission(JoinPoint joinPoint, HasPermission hasPermission) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null) {
            log.warn("No authentication found for method: {}", joinPoint.getSignature().getName());
            throw new RuntimeException("Authentication required");
        }

        evaluator.checkPermission(authentication, hasPermission);
        
        log.debug("Permission check passed for method: {} with permissions: {}", 
                joinPoint.getSignature().getName(), 
                java.util.Arrays.toString(hasPermission.value()));
    }
} 