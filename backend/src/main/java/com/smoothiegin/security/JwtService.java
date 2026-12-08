package com.smoothiegin.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final JwtProperties properties;
    private final SecretKey key;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        byte[] secret = properties.getJwtSecret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException(
                    "smoothiegin.security.jwt-secret must be at least 32 characters (set SMOOTHIEGIN_JWT_SECRET)");
        }
        this.key = Keys.hmacShaKeyFor(secret);
    }

    public String createToken(Long userId, String email) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(properties.getJwtExpirationMs());
        return Jwts.builder()
                .subject(email)
                .claim("uid", userId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(key)
                .compact();
    }

    public ParsedToken parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Number uid = claims.get("uid", Number.class);
            if (uid == null || claims.getSubject() == null) {
                return null;
            }
            return new ParsedToken(uid.longValue(), claims.getSubject());
        } catch (JwtException | IllegalArgumentException ex) {
            return null;
        }
    }

    public record ParsedToken(long userId, String email) {
    }
}
