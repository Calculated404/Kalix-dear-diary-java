package com.kalix.diary.service;

import com.kalix.diary.dto.request.CreateMoodLogRequest;
import com.kalix.diary.dto.response.MoodLogDto;
import com.kalix.diary.dto.response.PaginatedResponse;
import com.kalix.diary.entity.MoodLog;
import com.kalix.diary.entity.User;
import com.kalix.diary.repository.MoodLogRepository;
import com.kalix.diary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MoodService {

    private final MoodLogRepository moodLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public MoodLogDto create(UUID userId, CreateMoodLogRequest request) {
        String timezone = getUserTimezone(userId);
        LocalDate localDate = request.getLocalDate() != null 
                ? LocalDate.parse(request.getLocalDate())
                : LocalDate.now(ZoneId.of(timezone));

        MoodLog mood = MoodLog.builder()
                .userId(userId)
                .moodScore(request.getMoodScore())
                .note(request.getNote())
                .localDate(localDate)
                .source(request.getSource() != null ? request.getSource() : "api")
                .telegramMessageId(request.getTelegramMessageId())
                .build();

        MoodLog saved = moodLogRepository.save(mood);
        return toDto(saved);
    }

    public Optional<MoodLogDto> getById(UUID userId, UUID id) {
        return moodLogRepository.findByIdAndUserId(id, userId).map(this::toDto);
    }

    public PaginatedResponse<MoodLogDto> list(UUID userId, String range, int limit, int offset) {
        LocalDate startDate = calculateStartDate(range);

        Page<MoodLog> page = moodLogRepository.findByUserIdWithFilters(
                userId, startDate, PageRequest.of(offset / limit, limit)
        );

        return PaginatedResponse.<MoodLogDto>builder()
                .items(page.getContent().stream().map(this::toDto).toList())
                .total(page.getTotalElements())
                .limit(limit)
                .offset(offset)
                .hasMore(page.hasNext())
                .build();
    }

    @Transactional
    public boolean delete(UUID userId, UUID id) {
        Optional<MoodLog> moodOpt = moodLogRepository.findByIdAndUserId(id, userId);
        if (moodOpt.isEmpty()) {
            return false;
        }
        moodLogRepository.delete(moodOpt.get());
        return true;
    }

    private String getUserTimezone(UUID userId) {
        return userRepository.findById(userId)
                .map(User::getTimezone)
                .orElse("Europe/Berlin");
    }

    private LocalDate calculateStartDate(String range) {
        if (range == null) return null;
        return switch (range) {
            case "week" -> LocalDate.now().minusDays(7);
            case "month" -> LocalDate.now().minusDays(30);
            default -> null;
        };
    }

    private MoodLogDto toDto(MoodLog mood) {
        return MoodLogDto.builder()
                .id(mood.getId().toString())
                .userId(mood.getUserId().toString())
                .moodScore(mood.getMoodScore())
                .note(mood.getNote())
                .localDate(mood.getLocalDate().toString())
                .source(mood.getSource())
                .telegramMessageId(mood.getTelegramMessageId())
                .createdAt(mood.getCreatedAt().toString())
                .build();
    }
}
