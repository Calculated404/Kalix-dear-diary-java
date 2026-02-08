package com.kalix.diary.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateMoodLogRequest {
    @NotNull
    @Min(1)
    @Max(5)
    private Integer moodScore;

    private String note;
    private String source;
    private Long telegramMessageId;
    private String localDate;
}
