package com.kalix.diary.repository;

import com.kalix.diary.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TodoRepository extends JpaRepository<Todo, UUID> {

    Optional<Todo> findByIdAndUserId(UUID id, UUID userId);

    void deleteByIdAndUserId(UUID id, UUID userId);

    @Query("""
        SELECT t FROM Todo t 
        WHERE t.userId = :userId 
        AND (:status IS NULL OR :status = 'all' OR t.status = :status)
        AND (:startDate IS NULL OR t.localDate >= :startDate)
        ORDER BY 
            CASE WHEN t.status = 'open' THEN 0 ELSE 1 END,
            COALESCE(t.dueDate, CAST('9999-12-31' AS localdate)) ASC,
            t.priority DESC,
            t.createdAt DESC
    """)
    Page<Todo> findByUserIdWithFilters(
        UUID userId, 
        String status, 
        LocalDate startDate, 
        Pageable pageable
    );

    @Query("SELECT COUNT(t) FROM Todo t WHERE t.userId = :userId AND t.localDate >= :startDate")
    long countByUserIdAndLocalDateAfter(UUID userId, LocalDate startDate);

    @Query("SELECT COUNT(t) FROM Todo t WHERE t.userId = :userId AND t.status = 'done' AND t.completedAt >= :since")
    long countCompletedByUserIdSince(UUID userId, java.time.Instant since);

    @Query("""
        SELECT t.localDate as date, COUNT(t) as count 
        FROM Todo t 
        WHERE t.userId = :userId AND t.localDate >= :startDate 
        GROUP BY t.localDate 
        ORDER BY t.localDate
    """)
    java.util.List<Object[]> countByUserIdGroupedByLocalDate(UUID userId, LocalDate startDate);
}
