package com.example.taskflow_backend.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component // creates Spring Bean so we can inject in Service and Filter
public class JwtUtil {

    // secret key must be minimum 256 characters, keep this in app.properties or aws
    // secrets manager in prod
    private static final String SECRET_STRING = "TaskFlowSuperSecretKeyForJwtAuthentication2026!";

    // converting secret key to cryptographic secretKey Object
    private final SecretKey secretKey = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    // duration till which the token must be valid - milliseconds
    public static final long EXPIRATION_TIME = 1000 * 60 * 60 * 24;

    // 1. token generation
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(secretKey)
                .compact();
    }

    // 2. fetch Email from the token
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // 3. token validation
    public boolean isTokenValid(String token, String userEmail) {
        final String extractedEmail = extractEmail(token);
        // checks if the token of email matches the user
        return (extractedEmail.equals(userEmail) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey) // Verifies Signature
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
