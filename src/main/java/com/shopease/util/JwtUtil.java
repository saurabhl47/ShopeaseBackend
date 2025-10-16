package com.shopease.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component
public class JwtUtil {

    // Sign key (move to config/env for production)
    private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // Token validity (5 hours)
    private final long jwtExpirationMs = 5 * 60 * 60 * 1000;

    // Generate token with only subject (kept for compatibility)
    public String generateToken(String subject) {
        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    // Generate token with extra claims (e.g., authorities)
    public String generateToken(String subject, Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    // Validate token signature + expiration
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Extract subject (email/username)
    public String getSubjectFromToken(String token) {
        return getAllClaims(token).getSubject();
    }

    // Optional: extract authorities claim (if present)
    @SuppressWarnings("unchecked")
    public List<String> getAuthorities(String token) {
        Object val = getAllClaims(token).get("authorities");
        if (val instanceof List<?> list) {
            return (List<String>) list;
        }
        return java.util.Collections.emptyList();
    }

    private Claims getAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
