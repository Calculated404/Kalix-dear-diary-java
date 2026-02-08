package com.kalix.diary.repository;

import com.kalix.diary.entity.MoodLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MoodLogRepository extends JpaRepository<MoodLog, UUID> {

    Optional<MoodLog> findByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);

    @Query("""
        SELECT m FROM MoodLog m 
        WHERE m.userId = :userId 
        AND (:startDate IS NULL OR m.localDate >= :startDate)
        ORDER BY m.createdAt DESC
    """)
    Page<MoodLog> findByUserIdWithFilters(UUID userId, LocalDate startDate, Pageable pageable);

    @Query("SELECT AVG(m.moodScore) FROM MoodLog m WHERE m.userId = :userId AND m.localDate >= :startDate")
    Double avgMoodScoreByUserIdAndLocalDateAfter(UUID userId, LocalDate startDate);

    @Query("""
        SELECT m.moodScore, COUNT(m) 
        FROM MoodLog m 
        WHERE m.userId = :userId AND m.localDate >= :startDate 
        GROUP BY m.moodScore
    """)
    List<Object[]> countByMoodScoreForUser(UUID userId, LocalDate startDate);

    @Query("""
        SELECT m.localDate as date, AVG(m.moodScore) as avgMood 
        FROM MoodLog m 
        WHERE m.userId = :userId AND m.localDate >= :startDate 
        GROUP BY m.localDate 
        ORDER BY m.localDate
    """)
    List<Object[]> avgMoodByDateForUser(UUID userId, LocalDate startDate);
}
