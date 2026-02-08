package com.kalix.diary.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MoodLogDto {
    private String id;
    private String userId;
    private int moodScore;
    private String note;
    private String localDate;
    private String source;
    private Long telegramMessageId;
    private String createdAt;
}
