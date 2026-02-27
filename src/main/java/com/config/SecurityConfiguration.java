package com.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;
    private final CustomAuthorizationManager customAuthorizationManager;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.cors(cors -> cors.configurationSource(corsConfigurationSource()));

        http.csrf(csrf -> csrf.disable());

        http.authorizeHttpRequests(auth -> {
            auth.requestMatchers("/api/v1/auth/**").permitAll();
            auth.requestMatchers("/api/v1/auth/register").permitAll();
            auth.requestMatchers("/api/v1/auth/login").permitAll();
            auth.requestMatchers("/api/v1/auth/authenticate").permitAll();
            auth.requestMatchers("/api/v1/auth/refresh").permitAll();
            auth.requestMatchers("/api/v1/auth/request-token").permitAll();
            auth.requestMatchers("/api/v1/auth/exchange-token").permitAll();
            auth.requestMatchers("/api/v1/auth/verify").permitAll();
            
            // Health check
            auth.requestMatchers("/actuator/health").permitAll();
            
            // Swagger/OpenAPI
            auth.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll();
            
            // H2 Console (for development)
            auth.requestMatchers("/h2-console/**").permitAll();
            
            // WebSocket endpoints (for development - should be secured in production)
            auth.requestMatchers("/ws/**").permitAll();
            auth.requestMatchers("/ws").permitAll();
            
            // Use custom authorization manager for protected endpoints
            auth.requestMatchers("/api/servers/**").access(customAuthorizationManager);
            auth.requestMatchers("/api/users/**").access(customAuthorizationManager);
            auth.requestMatchers("/api/channels/**").access(customAuthorizationManager);
            auth.requestMatchers("/api/messages/**").access(customAuthorizationManager);
            auth.requestMatchers("/api/admin/**").access(customAuthorizationManager);
            
            // All other requests need authentication
            auth.anyRequest().authenticated();
        });

        // 4. Config session
        http.sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

        // 5. Config AuthenticationProvider
        http.authenticationProvider(authenticationProvider);

        // 6. Thêm filter JWT
        http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // 7. Disable frame options for H2 console
        http.headers(headers -> headers.frameOptions().disable());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}


