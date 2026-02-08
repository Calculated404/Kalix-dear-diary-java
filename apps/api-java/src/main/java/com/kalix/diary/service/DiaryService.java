package com.kalix.diary.service;

import com.kalix.diary.dto.request.CreateDiaryEntryRequest;
import com.kalix.diary.dto.response.DiaryEntryDto;
import com.kalix.diary.dto.response.PaginatedResponse;
import com.kalix.diary.entity.DiaryEntry;
import com.kalix.diary.entity.User;
import com.kalix.diary.repository.DiaryEntryRepository;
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
public class DiaryService {

    private final DiaryEntryRepository diaryEntryRepository;
    private final UserRepository userRepository;

    @Transactional
    public DiaryEntryDto create(UUID userId, CreateDiaryEntryRequest request) {
        String timezone = getUserTimezone(userId);
        LocalDate localDate = request.getLocalDate() != null 
                ? LocalDate.parse(request.getLocalDate())
                : LocalDate.now(ZoneId.of(timezone));

        DiaryEntry entry = DiaryEntry.builder()
                .userId(userId)
                .rawText(request.getRawText())
                .localDate(localDate)
                .tags(request.getTags() != null ? request.getTags() : java.util.Collections.emptyList())
                .source(request.getSource() != null ? request.getSource() : "api")
                .telegramMessageId(request.getTelegramMessageId())
                .build();

        DiaryEntry saved = diaryEntryRepository.save(entry);
        return toDto(saved);
    }

    public Optional<DiaryEntryDto> getById(UUID userId, UUID id) {
        return diaryEntryRepository.findByIdAndUserId(id, userId).map(this::toDto);
    }

    public PaginatedResponse<DiaryEntryDto> list(UUID userId, String range, String search, int limit, int offset) {
        LocalDate startDate = calculateStartDate(range);

        Page<DiaryEntry> page = diaryEntryRepository.findByUserIdWithFilters(
                userId, startDate, search, PageRequest.of(offset / limit, limit)
        );

        return PaginatedResponse.<DiaryEntryDto>builder()
                .items(page.getContent().stream().map(this::toDto).toList())
                .total(page.getTotalElements())
                .limit(limit)
                .offset(offset)
                .hasMore(page.hasNext())
                .build();
    }

    @Transactional
    public boolean delete(UUID userId, UUID id) {
        Optional<DiaryEntry> entryOpt = diaryEntryRepository.findByIdAndUserId(id, userId);
        if (entryOpt.isEmpty()) {
            return false;
        }
        diaryEntryRepository.delete(entryOpt.get());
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

    private DiaryEntryDto toDto(DiaryEntry entry) {
        return DiaryEntryDto.builder()
                .id(entry.getId().toString())
                .userId(entry.getUserId().toString())
                .rawText(entry.getRawText())
                .wordCount(entry.getWordCount() != null ? entry.getWordCount() : 0)
                .localDate(entry.getLocalDate().toString())
                .tags(entry.getTags())
                .source(entry.getSource())
                .telegramMessageId(entry.getTelegramMessageId())
                .createdAt(entry.getCreatedAt().toString())
                .updatedAt(entry.getUpdatedAt().toString())
                .build();
    }
}
