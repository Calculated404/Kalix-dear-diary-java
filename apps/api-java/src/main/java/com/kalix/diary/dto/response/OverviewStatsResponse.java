package com.kalix.diary.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class OverviewStatsResponse {
    private long todosCreated;
    private long todosCompleted;
    private double completionRate;
    private long diaryEntryCount;
    private long wordCount;
    private Double moodAvg;
    private Map<String, Long> moodDistribution;
}
