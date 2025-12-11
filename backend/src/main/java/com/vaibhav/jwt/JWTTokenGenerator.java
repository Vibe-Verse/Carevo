package com.vaibhav.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Component
public class JWTTokenGenerator {

    // Read secret key from application.properties
    @Value("${jwt.secret}")
    private String secretKey;
    
    @Value("${jwt.expiration:36000000}")
    private long jwtExpiration; // Default to 10 hours if not specified

    private SecretKey getSigningKey() {
        try {
            // Ensure the secret key is properly formatted Base64
            String cleanSecret = secretKey.trim();
            
            // Base64 strings should be multiples of 4 characters (with padding)
            // Add padding if needed
            int remainder = cleanSecret.length() % 4;
            if (remainder > 0) {
                cleanSecret += "=".repeat(4 - remainder);
            }
            
            byte[] keyBytes = Base64.getDecoder().decode(cleanSecret);
            
            // For HS256, we need at least 256 bits (32 bytes)
            if (keyBytes.length < 32) {
                throw new IllegalArgumentException("JWT secret key must be at least 256 bits (32 bytes)");
            }
            
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid JWT secret key format: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error decoding JWT secret key: " + e.getMessage(), e);
        }
    }

    // ===================== CLAIM EXTRACTION =====================

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractEmail(String token) {
        return extractClaim(token, claims -> claims.get("email", String.class));
    }

    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    public <T> T extractClaim(String token, java.util.function.Function<Claims, T> resolver) {
        final Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        SecretKey key = getSigningKey();
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            throw new RuntimeException("Invalid JWT token: " + e.getMessage());
        }
    }

    // ===================== TOKEN VALIDATION =====================

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    // ===================== TOKEN GENERATION =====================

    public String generateToken(UserDetails userDetails, String role) {
        SecretKey key = getSigningKey();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("email", userDetails.getUsername())
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(key)  // Recommended usage for JJWT 0.12
                .compact();
    }
}
