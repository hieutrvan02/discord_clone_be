package com.service;

import com.config.JwtProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    private final JwtProperties jwtProperties;

    public String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long ttlMillis
    ) {
        long now = System.currentTimeMillis();
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + ttlMillis))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateAccessToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, jwtProperties.getAccessTokenValidity());
    }

    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "REFRESH");
        return buildToken(claims, userDetails, jwtProperties.getRefreshTokenValidity());
    }

    public String generateRequestToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "REQUEST");
        return buildToken(claims, userDetails, jwtProperties.getRequestTokenValidity());
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (JwtException e) {
            log.warn("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    public boolean isAccessTokenValid(String token, UserDetails userDetails) {
        try {
            return isTokenValid(token, userDetails)
                    && !"REQUEST".equals(extractClaim(token, c -> c.get("type", String.class)))
                    && !"REFRESH".equals(extractClaim(token, c -> c.get("type", String.class)));
        } catch (JwtException e) {
            log.warn("Invalid access token: {}", e.getMessage());
            return false;
        }
    }

    public boolean isRefreshTokenValid(String token, UserDetails userDetails) {
        try {
            return isTokenValid(token, userDetails)
                    && "REFRESH".equals(extractClaim(token, c -> c.get("type", String.class)));
        } catch (JwtException e) {
            log.warn("Invalid refresh token: {}", e.getMessage());
            return false;
        }
    }

    public boolean isRequestTokenValid(String token, UserDetails userDetails) {
        try {
            return isTokenValid(token, userDetails)
                    && "REQUEST".equals(extractClaim(token, c -> c.get("type", String.class)));
        } catch (JwtException e) {
            log.warn("Invalid request token: {}", e.getMessage());
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public Date extractExpirationDate(String token) {
        return extractExpiration(token);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.getSecretKey());
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Jws<Claims> validateRequestToken(String token) {
        Jws<Claims> jws = Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token);

        String type = jws.getBody().get("type", String.class);
        if (!"REQUEST".equals(type)) {
            throw new JwtException("Token is not a request token");
        }
        return jws;
    }

    public Jws<Claims> validateAccessToken(String token) {
        Jws<Claims> jws = Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token);

        String type = jws.getBody().get("type", String.class);
        if ("REQUEST".equals(type) || "REFRESH".equals(type)) {
            throw new JwtException("Token is not an access token");
        }
        return jws;
    }

    public Jws<Claims> validateRefreshToken(String token) {
        Jws<Claims> jws = Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token);

        String type = jws.getBody().get("type", String.class);
        if (!"REFRESH".equals(type)) {
            throw new JwtException("Token is not a refresh token");
        }
        return jws;
    }
}

