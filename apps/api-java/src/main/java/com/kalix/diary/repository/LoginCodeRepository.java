package com.kalix.diary.repository;

import com.kalix.diary.entity.LoginCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoginCodeRepository extends JpaRepository<LoginCode, UUID> {

    @Query("""
        SELECT lc FROM LoginCode lc 
        WHERE lc.code = :code 
        AND lc.usedAt IS NULL 
        AND lc.expiresAt > :now
    """)
    Optional<LoginCode> findValidByCode(String code, Instant now);

    @Modifying
    @Query("UPDATE LoginCode lc SET lc.usedAt = :usedAt WHERE lc.id = :id")
    void markAsUsed(UUID id, Instant usedAt);
}
