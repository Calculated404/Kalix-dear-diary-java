package com.kalix.diary.controller;

import com.kalix.diary.dto.request.CreateDiaryEntryRequest;
import com.kalix.diary.dto.response.DiaryEntryDto;
import com.kalix.diary.dto.response.PaginatedResponse;
import com.kalix.diary.security.AuthContext;
import com.kalix.diary.service.DiaryService;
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
@RequestMapping("/api/diary")
@RequiredArgsConstructor
@Tag(name = "Diary", description = "Diary entry endpoints")
public class DiaryController {

    private final DiaryService diaryService;

    @PostMapping
    @Operation(summary = "Create a new diary entry")
    public ResponseEntity<?> create(
            @AuthenticationPrincipal AuthContext auth,
            @Valid @RequestBody CreateDiaryEntryRequest request
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        DiaryEntryDto entry = diaryService.create(auth.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(entry);
    }

    @GetMapping
    @Operation(summary = "Get diary entries with optional filtering")
    public ResponseEntity<?> list(
            @AuthenticationPrincipal AuthContext auth,
            @RequestParam(defaultValue = "all") String range,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        PaginatedResponse<DiaryEntryDto> result = diaryService.list(auth.getUserId(), range, search, limit, offset);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single diary entry by ID")
    public ResponseEntity<?> getById(
            @AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID id
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Optional<DiaryEntryDto> entry = diaryService.getById(auth.getUserId(), id);
        if (entry.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Diary entry not found"
            ));
        }

        return ResponseEntity.ok(entry.get());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a diary entry")
    public ResponseEntity<?> delete(
            @AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID id
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        boolean deleted = diaryService.delete(auth.getUserId(), id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Diary entry not found"
            ));
        }

        return ResponseEntity.noContent().build();
    }
}
