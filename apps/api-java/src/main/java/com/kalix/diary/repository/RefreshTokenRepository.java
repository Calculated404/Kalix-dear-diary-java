package com.kalix.diary.repository;

import com.kalix.diary.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    @Query("""
        SELECT rt FROM RefreshToken rt 
        WHERE rt.userId = :userId 
        AND rt.tokenHash = :tokenHash 
        AND rt.revokedAt IS NULL 
        AND rt.expiresAt > :now
    """)
    Optional<RefreshToken> findValidByUserIdAndTokenHash(UUID userId, String tokenHash, Instant now);

    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.revokedAt = :revokedAt WHERE rt.userId = :userId AND rt.revokedAt IS NULL")
    void revokeAllByUserId(UUID userId, Instant revokedAt);
}
