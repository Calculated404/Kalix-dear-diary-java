package com.kalix.diary.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateDiaryEntryRequest {
    @NotBlank
    private String rawText;

    private List<String> tags;
    private String source;
    private Long telegramMessageId;
    private String localDate;
}
