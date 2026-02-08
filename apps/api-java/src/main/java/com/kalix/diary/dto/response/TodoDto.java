package com.kalix.diary.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TodoDto {
    private String id;
    private String userId;
    private String title;
    private String description;
    private String status;
    private int priority;
    private String dueDate;
    private String dueTime;
    private String completedAt;
    private String localDate;
    private List<String> tags;
    private String source;
    private Long telegramMessageId;
    private String createdAt;
    private String updatedAt;
}
