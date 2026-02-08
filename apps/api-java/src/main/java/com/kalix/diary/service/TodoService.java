package com.kalix.diary.service;

import com.kalix.diary.dto.request.CreateTodoRequest;
import com.kalix.diary.dto.request.UpdateTodoRequest;
import com.kalix.diary.dto.response.PaginatedResponse;
import com.kalix.diary.dto.response.TodoDto;
import com.kalix.diary.entity.Todo;
import com.kalix.diary.entity.User;
import com.kalix.diary.repository.TodoRepository;
import com.kalix.diary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    @Transactional
    public TodoDto create(UUID userId, CreateTodoRequest request) {
        String timezone = getUserTimezone(userId);

        Todo todo = Todo.builder()
                .userId(userId)
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : 0)
                .dueDate(parseDate(request.getDueDate()))
                .dueTime(parseTime(request.getDueTime()))
                .tags(request.getTags() != null ? request.getTags() : java.util.Collections.emptyList())
                .source(request.getSource() != null ? request.getSource() : "api")
                .telegramMessageId(request.getTelegramMessageId())
                .localDate(LocalDate.now(ZoneId.of(timezone)))
                .build();

        Todo saved = todoRepository.save(todo);
        return toDto(saved);
    }

    public Optional<TodoDto> getById(UUID userId, UUID id) {
        return todoRepository.findByIdAndUserId(id, userId).map(this::toDto);
    }

    public PaginatedResponse<TodoDto> list(UUID userId, String range, String status, int limit, int offset) {
        LocalDate startDate = calculateStartDate(range);
        String statusFilter = "all".equals(status) ? null : status;

        Page<Todo> page = todoRepository.findByUserIdWithFilters(
                userId, statusFilter, startDate, PageRequest.of(offset / limit, limit)
        );

        return PaginatedResponse.<TodoDto>builder()
                .items(page.getContent().stream().map(this::toDto).toList())
                .total(page.getTotalElements())
                .limit(limit)
                .offset(offset)
                .hasMore(page.hasNext())
                .build();
    }

    @Transactional
    public Optional<TodoDto> update(UUID userId, UUID id, UpdateTodoRequest request) {
        Optional<Todo> todoOpt = todoRepository.findByIdAndUserId(id, userId);
        if (todoOpt.isEmpty()) {
            return Optional.empty();
        }

        Todo todo = todoOpt.get();

        if (request.getTitle() != null) todo.setTitle(request.getTitle());
        if (request.getDescription() != null) todo.setDescription(request.getDescription());
        if (request.getPriority() != null) todo.setPriority(request.getPriority());
        if (request.getDueDate() != null) todo.setDueDate(parseDate(request.getDueDate()));
        if (request.getDueTime() != null) todo.setDueTime(parseTime(request.getDueTime()));
        if (request.getTags() != null) todo.setTags(request.getTags());
        if (request.getStatus() != null) {
            todo.setStatus(request.getStatus());
            if ("done".equals(request.getStatus())) {
                todo.setCompletedAt(Instant.now());
            } else {
                todo.setCompletedAt(null);
            }
        }

        Todo saved = todoRepository.save(todo);
        return Optional.of(toDto(saved));
    }

    @Transactional
    public Optional<TodoDto> complete(UUID userId, UUID id) {
        Optional<Todo> todoOpt = todoRepository.findByIdAndUserId(id, userId);
        if (todoOpt.isEmpty()) {
            return Optional.empty();
        }

        Todo todo = todoOpt.get();
        todo.setStatus("done");
        todo.setCompletedAt(Instant.now());

        Todo saved = todoRepository.save(todo);
        return Optional.of(toDto(saved));
    }

    @Transactional
    public boolean delete(UUID userId, UUID id) {
        Optional<Todo> todoOpt = todoRepository.findByIdAndUserId(id, userId);
        if (todoOpt.isEmpty()) {
            return false;
        }
        todoRepository.delete(todoOpt.get());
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

    private LocalDate parseDate(String date) {
        return date != null ? LocalDate.parse(date) : null;
    }

    private LocalTime parseTime(String time) {
        return time != null ? LocalTime.parse(time) : null;
    }

    private TodoDto toDto(Todo todo) {
        return TodoDto.builder()
                .id(todo.getId().toString())
                .userId(todo.getUserId().toString())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .status(todo.getStatus())
                .priority(todo.getPriority() != null ? todo.getPriority() : 0)
                .dueDate(todo.getDueDate() != null ? todo.getDueDate().toString() : null)
                .dueTime(todo.getDueTime() != null ? todo.getDueTime().toString() : null)
                .completedAt(todo.getCompletedAt() != null ? todo.getCompletedAt().toString() : null)
                .localDate(todo.getLocalDate().toString())
                .tags(todo.getTags())
                .source(todo.getSource())
                .telegramMessageId(todo.getTelegramMessageId())
                .createdAt(todo.getCreatedAt().toString())
                .updatedAt(todo.getUpdatedAt().toString())
                .build();
    }
}
