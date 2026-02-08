package com.kalix.diary.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpsertTelegramUserRequest {
    @NotNull
    private Long telegramUserId;

    private String username;
    private String displayName;
}
