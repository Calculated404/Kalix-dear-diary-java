package com.kalix.diary.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DiaryEntryDto {
    private String id;
    private String userId;
    private String rawText;
    private int wordCount;
    private String localDate;
    private List<String> tags;
    private String source;
    private Long telegramMessageId;
    private String createdAt;
    private String updatedAt;
}
