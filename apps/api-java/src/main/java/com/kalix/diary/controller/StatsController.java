package com.kalix.diary.controller;

import com.kalix.diary.dto.response.OverviewStatsResponse;
import com.kalix.diary.security.AuthContext;
import com.kalix.diary.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Tag(name = "Stats", description = "Statistics and analytics endpoints")
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/overview")
    @Operation(summary = "Get overview statistics for the dashboard")
    public ResponseEntity<?> overview(
            @AuthenticationPrincipal AuthContext auth,
            @RequestParam(defaultValue = "month") String range
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        OverviewStatsResponse stats = statsService.getOverview(auth.getUserId(), range);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/todos/timeseries")
    @Operation(summary = "Get todos created/completed timeseries data")
    public ResponseEntity<?> todosTimeseries(
            @AuthenticationPrincipal AuthContext auth,
            @RequestParam(defaultValue = "month") String range
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Map<String, Object> data = statsService.getTodosTimeseries(auth.getUserId(), range);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/moods/timeseries")
    @Operation(summary = "Get average mood timeseries data")
    public ResponseEntity<?> moodsTimeseries(
            @AuthenticationPrincipal AuthContext auth,
            @RequestParam(defaultValue = "month") String range
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Map<String, Object> data = statsService.getMoodsTimeseries(auth.getUserId(), range);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/heatmap")
    @Operation(summary = "Get heatmap data for year-in-pixels view")
    public ResponseEntity<?> heatmap(
            @AuthenticationPrincipal AuthContext auth,
            @RequestParam(defaultValue = "year") String range,
            @RequestParam(defaultValue = "activity") String type
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Map<String, Object> data = statsService.getHeatmap(auth.getUserId(), range, type);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/activity")
    @Operation(summary = "Get recent activity feed")
    public ResponseEntity<?> activity(
            @AuthenticationPrincipal AuthContext auth,
            @RequestParam(defaultValue = "20") int limit
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        List<Map<String, Object>> activity = statsService.getRecentActivity(auth.getUserId(), limit);
        return ResponseEntity.ok(activity);
    }
}
