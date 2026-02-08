package com.kalix.diary.repository;

import com.kalix.diary.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByTelegramUserId(Long telegramUserId);

    boolean existsByEmail(String email);

    boolean existsByTelegramUserId(Long telegramUserId);

    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :lastLoginAt WHERE u.id = :id")
    void updateLastLoginAt(UUID id, Instant lastLoginAt);

    @Modifying
    @Query("UPDATE User u SET u.timezone = :timezone WHERE u.id = :id")
    void updateTimezone(UUID id, String timezone);

    @Modifying
    @Query("UPDATE User u SET u.displayName = :displayName WHERE u.id = :id")
    void updateDisplayName(UUID id, String displayName);
}
