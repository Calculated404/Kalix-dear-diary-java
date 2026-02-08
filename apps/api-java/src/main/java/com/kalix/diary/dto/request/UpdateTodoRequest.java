package com.kalix.diary.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class UpdateTodoRequest {
    private String title;
    private String description;
    private Integer priority;
    private String dueDate;
    private String dueTime;
    private List<String> tags;
    private String status;
}
