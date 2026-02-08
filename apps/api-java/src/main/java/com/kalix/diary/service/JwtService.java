package com.kalix.diary.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration}") long accessTokenExpiration,
            @Value("${app.jwt.refresh-token-expiration}") long refreshTokenExpiration
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    public String generateAccessToken(UUID userId) {
        return generateToken(userId, "access", accessTokenExpiration);
    }

    public String generateRefreshToken(UUID userId) {
        return generateToken(userId, "refresh", refreshTokenExpiration);
    }

    private String generateToken(UUID userId, String type, long expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", type)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    public TokenClaims validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String userId = claims.getSubject();
            String type = claims.get("type", String.class);

            return new TokenClaims(UUID.fromString(userId), type, true, null);
        } catch (ExpiredJwtException e) {
            return new TokenClaims(null, null, false, "Token expired");
        } catch (JwtException e) {
            return new TokenClaims(null, null, false, "Invalid token");
        }
    }

    public record TokenClaims(UUID userId, String type, boolean valid, String error) {
        public boolean isAccessToken() {
            return valid && "access".equals(type);
        }

        public boolean isRefreshToken() {
            return valid && "refresh".equals(type);
        }
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpiration / 1000;
    }

    public long getRefreshTokenExpirationSeconds() {
        return refreshTokenExpiration / 1000;
    }
}
