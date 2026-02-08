package com.kalix.diary.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreateTodoRequest {
    @NotBlank
    @Size(max = 500)
    private String title;

    private String description;
    private Integer priority;
    private String dueDate;
    private String dueTime;
    private List<String> tags;
    private String source;
    private Long telegramMessageId;
}
