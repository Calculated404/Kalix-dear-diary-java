package com.kalix.diary.security;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class AuthContext {
    private UUID userId;
    private String type; // "jwt" or "service_token"
    private boolean isServiceToken;

    public static AuthContext jwt(UUID userId) {
        return new AuthContext(userId, "jwt", false);
    }

    public static AuthContext serviceToken(UUID userId) {
        return new AuthContext(userId, "service_token", true);
    }
}
