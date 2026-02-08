package com.kalix.diary.controller;

import com.kalix.diary.dto.request.CreateTodoRequest;
import com.kalix.diary.dto.request.UpdateTodoRequest;
import com.kalix.diary.dto.response.PaginatedResponse;
import com.kalix.diary.dto.response.TodoDto;
import com.kalix.diary.security.AuthContext;
import com.kalix.diary.service.TodoService;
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
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@Tag(name = "Todos", description = "Todo management endpoints")
public class TodoController {

    private final TodoService todoService;

    @PostMapping
    @Operation(summary = "Create a new todo")
    public ResponseEntity<?> create(
            @AuthenticationPrincipal AuthContext auth,
            @Valid @RequestBody CreateTodoRequest request
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        TodoDto todo = todoService.create(auth.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(todo);
    }

    @GetMapping
    @Operation(summary = "Get todos with optional filtering")
    public ResponseEntity<?> list(
            @AuthenticationPrincipal AuthContext auth,
            @RequestParam(defaultValue = "all") String range,
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        PaginatedResponse<TodoDto> result = todoService.list(auth.getUserId(), range, status, limit, offset);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single todo by ID")
    public ResponseEntity<?> getById(
            @AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID id
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Optional<TodoDto> todo = todoService.getById(auth.getUserId(), id);
        if (todo.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Todo not found"
            ));
        }

        return ResponseEntity.ok(todo.get());
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update a todo")
    public ResponseEntity<?> update(
            @AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTodoRequest request
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Optional<TodoDto> todo = todoService.update(auth.getUserId(), id, request);
        if (todo.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Todo not found"
            ));
        }

        return ResponseEntity.ok(todo.get());
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Mark a todo as complete")
    public ResponseEntity<?> complete(
            @AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID id
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Optional<TodoDto> todo = todoService.complete(auth.getUserId(), id);
        if (todo.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Todo not found"
            ));
        }

        return ResponseEntity.ok(todo.get());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a todo")
    public ResponseEntity<?> delete(
            @AuthenticationPrincipal AuthContext auth,
            @PathVariable UUID id
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        boolean deleted = todoService.delete(auth.getUserId(), id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Todo not found"
            ));
        }

        return ResponseEntity.noContent().build();
    }
}
