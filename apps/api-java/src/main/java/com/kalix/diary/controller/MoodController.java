package com.kalix.diary.controller;

import com.kalix.diary.dto.request.CreateMoodLogRequest;
import com.kalix.diary.dto.response.MoodLogDto;
import com.kalix.diary.dto.response.PaginatedResponse;
import com.kalix.diary.security.AuthContext;
import com.kalix.diary.service.MoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/moods")
@RequiredArgsConstructor
@Tag(name = "Moods", description = "Mood log endpoints")
public class MoodController {

    private final MoodService moodService;

    @PostMapping
    @Operation(summary = "Log a new mood entry")
    public ResponseEntity<?> create(
            @AuthenticationPrincipal AuthContext auth,
            @Valid @RequestBody CreateMoodLogRequest request
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        MoodLogDto mood = moodService.create(auth.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(mood);
    }

    @GetMapping
    @Operation(summary = "Get mood logs with optional filtering")
    public ResponseEntity<?> list(
            @AuthenticationPrincipal AuthContext auth,
            @RequestParam(defaultValue = "all") String range,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        PaginatedResponse<MoodLogDto> result = moodService.list(auth.getUserId(), range, limit, offset);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single mood log by ID")
    public ResponseEntity<?> getById(
            @AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID id
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Optional<MoodLogDto> mood = moodService.getById(auth.getUserId(), id);
        if (mood.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Mood log not found"
            ));
        }

        return ResponseEntity.ok(mood.get());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a mood log")
    public ResponseEntity<?> delete(
            @AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID id
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        boolean deleted = moodService.delete(auth.getUserId(), id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Mood log not found"
            ));
        }

        return ResponseEntity.noContent().build();
    }
}
