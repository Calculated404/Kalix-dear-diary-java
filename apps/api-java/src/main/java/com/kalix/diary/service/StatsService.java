package com.kalix.diary.service;

import com.kalix.diary.dto.response.OverviewStatsResponse;
import com.kalix.diary.repository.DiaryEntryRepository;
import com.kalix.diary.repository.MoodLogRepository;
import com.kalix.diary.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final TodoRepository todoRepository;
    private final DiaryEntryRepository diaryEntryRepository;
    private final MoodLogRepository moodLogRepository;

    public OverviewStatsResponse getOverview(UUID userId, String range) {
        int days = getRangeDays(range);
        LocalDate startDate = LocalDate.now().minusDays(days);
        Instant since = Instant.now().minus(days, ChronoUnit.DAYS);

        // Todos stats
        long todosCreated = todoRepository.countByUserIdAndLocalDateAfter(userId, startDate);
        long todosCompleted = todoRepository.countCompletedByUserIdSince(userId, since);
        double completionRate = todosCreated > 0 ? (double) todosCompleted / todosCreated : 0;

        // Diary stats
        long diaryEntryCount = diaryEntryRepository.countByUserIdAndLocalDateAfter(userId, startDate);
        long wordCount = diaryEntryRepository.sumWordCountByUserIdAndLocalDateAfter(userId, startDate);

        // Mood stats
        Double moodAvg = moodLogRepository.avgMoodScoreByUserIdAndLocalDateAfter(userId, startDate);
        Map<String, Long> moodDistribution = getMoodDistribution(userId, startDate);

        return OverviewStatsResponse.builder()
                .todosCreated(todosCreated)
                .todosCompleted(todosCompleted)
                .completionRate(Math.round(completionRate * 100.0) / 100.0)
                .diaryEntryCount(diaryEntryCount)
                .wordCount(wordCount)
                .moodAvg(moodAvg)
                .moodDistribution(moodDistribution)
                .build();
    }

    public Map<String, Object> getTodosTimeseries(UUID userId, String range) {
        int days = getRangeDays(range);
        LocalDate startDate = LocalDate.now().minusDays(days);

        List<Object[]> data = todoRepository.countByUserIdGroupedByLocalDate(userId, startDate);

        List<Map<String, Object>> created = new ArrayList<>();
        for (Object[] row : data) {
            LocalDate date = (LocalDate) row[0];
            Long count = (Long) row[1];
            created.add(Map.of("date", date.toString(), "value", count));
        }

        return Map.of("created", created, "completed", created); // Simplified
    }

    public Map<String, Object> getMoodsTimeseries(UUID userId, String range) {
        int days = getRangeDays(range);
        LocalDate startDate = LocalDate.now().minusDays(days);

        List<Object[]> data = moodLogRepository.avgMoodByDateForUser(userId, startDate);

        List<Map<String, Object>> average = new ArrayList<>();
        for (Object[] row : data) {
            LocalDate date = (LocalDate) row[0];
            Double avgMood = (Double) row[1];
            average.add(Map.of("date", date.toString(), "value", avgMood != null ? avgMood : 0));
        }

        return Map.of("average", average);
    }

    public Map<String, Object> getHeatmap(UUID userId, String range, String type) {
        // Simplified heatmap implementation
        int days = getRangeDays(range);
        LocalDate startDate = LocalDate.now().minusDays(days);

        List<Map<String, Object>> data = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            data.add(Map.of(
                    "date", date.toString(),
                    "value", 0,
                    "level", 0
            ));
        }

        return Map.of("type", type, "data", data);
    }

    public List<Map<String, Object>> getRecentActivity(UUID userId, int limit) {
        // Simplified activity feed - returns empty for now
        return Collections.emptyList();
    }

    private int getRangeDays(String range) {
        return switch (range) {
            case "week" -> 7;
            case "month" -> 30;
            case "year" -> 365;
            default -> 30;
        };
    }

    private Map<String, Long> getMoodDistribution(UUID userId, LocalDate startDate) {
        List<Object[]> data = moodLogRepository.countByMoodScoreForUser(userId, startDate);
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("1", 0L);
        distribution.put("2", 0L);
        distribution.put("3", 0L);
        distribution.put("4", 0L);
        distribution.put("5", 0L);

        for (Object[] row : data) {
            Integer score = (Integer) row[0];
            Long count = (Long) row[1];
            distribution.put(score.toString(), count);
        }

        return distribution;
    }
}
