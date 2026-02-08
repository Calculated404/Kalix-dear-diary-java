package com.kalix.diary.repository;

import com.kalix.diary.entity.DiaryEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DiaryEntryRepository extends JpaRepository<DiaryEntry, UUID> {

    Optional<DiaryEntry> findByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);

    @Query("""
        SELECT d FROM DiaryEntry d 
        WHERE d.userId = :userId 
        AND (:startDate IS NULL OR d.localDate >= :startDate)
        AND (:search IS NULL OR LOWER(d.rawText) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY d.createdAt DESC
    """)
    Page<DiaryEntry> findByUserIdWithFilters(
        UUID userId, 
        LocalDate startDate, 
        String search,
        Pageable pageable
    );

    @Query("SELECT COUNT(d) FROM DiaryEntry d WHERE d.userId = :userId AND d.localDate >= :startDate")
    long countByUserIdAndLocalDateAfter(UUID userId, LocalDate startDate);

    @Query("SELECT COALESCE(SUM(d.wordCount), 0) FROM DiaryEntry d WHERE d.userId = :userId AND d.localDate >= :startDate")
    long sumWordCountByUserIdAndLocalDateAfter(UUID userId, LocalDate startDate);
}
