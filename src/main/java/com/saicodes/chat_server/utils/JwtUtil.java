package com.saicodes.chat_server.utils;

import com.saicodes.chat_server.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtUtil {


    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration.seconds}")
    private long expiration;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String userId, Role role) {
        return Jwts.builder()
                .issuer("ChatServer")
                .subject(userId)
                .claim("role", "ROLE_"+role.name())
                .issuedAt(new Date())
                .expiration(new Date(Instant.now().plusSeconds(expiration).toEpochMilli()))
                .signWith(getSecretKey(), Jwts.SIG.HS256)
                .compact();
    }

    public boolean validateToken(String token, String email) {
        try {
            Claims claims = extractClaims(token);
            String emailFromToken = claims.getSubject();
            Date tokenExpiration = claims.getExpiration();

            return email.equals(emailFromToken) && tokenExpiration.after(new Date());
        } catch (Exception e) {
            return false;
        }


    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .requireIssuer("ChatServer")
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUserId(String token) {
        return extractClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return extractClaims(token).get("role", String.class);
    }
}
