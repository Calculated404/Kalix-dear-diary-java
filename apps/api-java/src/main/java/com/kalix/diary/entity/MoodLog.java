package com.kalix.diary.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "mood_logs", schema = "dear_diary")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MoodLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "mood_score", nullable = false)
    private Integer moodScore;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "local_date", nullable = false)
    private LocalDate localDate;

    @Column(name = "source", length = 50)
    @Builder.Default
    private String source = "api";

    @Column(name = "telegram_message_id")
    private Long telegramMessageId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
}
