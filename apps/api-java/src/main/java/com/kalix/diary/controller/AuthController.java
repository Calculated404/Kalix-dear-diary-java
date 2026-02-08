package com.kalix.diary.controller;

import com.kalix.diary.dto.request.LoginRequest;
import com.kalix.diary.dto.request.RegisterRequest;
import com.kalix.diary.dto.request.UpsertTelegramUserRequest;
import com.kalix.diary.dto.response.LoginResponse;
import com.kalix.diary.entity.User;
import com.kalix.diary.security.AuthContext;
import com.kalix.diary.service.JwtService;
import com.kalix.diary.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication endpoints")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/register")
    @Operation(summary = "Create new user with email and password")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.createByEmail(
                request.getEmail(),
                request.getPassword(),
                request.getDisplayName()
        );

        if (user == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "error", "email_exists",
                    "message", "An account with this email already exists"
            ));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Account created. You can now log in.",
                "user", Map.of(
                        "id", user.getId().toString(),
                        "email", user.getEmail(),
                        "displayName", user.getDisplayName()
                )
        ));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate with email/password or login code")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        Optional<User> userOpt;

        if (request.getLoginCode() != null) {
            userOpt = userService.verifyLoginCode(request.getLoginCode());
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "error", "invalid_code",
                        "message", "Invalid or expired login code"
                ));
            }
        } else if (request.getEmail() != null && request.getPassword() != null) {
            userOpt = userService.verifyPassword(request.getEmail(), request.getPassword());
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "error", "invalid_credentials",
                        "message", "Invalid email or password"
                ));
            }
        } else {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "validation_error",
                    "message", "Either loginCode or email+password required"
            ));
        }

        User user = userOpt.get();

        String accessToken = jwtService.generateAccessToken(user.getId());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        userService.storeRefreshToken(user.getId(), refreshToken, jwtService.getRefreshTokenExpirationSeconds());
        userService.updateLastLogin(user.getId());

        return ResponseEntity.ok(LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .user(LoginResponse.UserInfo.builder()
                        .id(user.getId().toString())
                        .displayName(user.getDisplayName())
                        .timezone(user.getTimezone())
                        .build())
                .build());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");

        if (refreshToken == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "validation_error",
                    "message", "refreshToken required"
            ));
        }

        JwtService.TokenClaims claims = jwtService.validateToken(refreshToken);

        if (!claims.isRefreshToken()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "error", "invalid_token",
                    "message", claims.error() != null ? claims.error() : "Invalid token type"
            ));
        }

        if (!userService.verifyRefreshToken(claims.userId(), refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "error", "invalid_token",
                    "message", "Refresh token revoked or expired"
            ));
        }

        String accessToken = jwtService.generateAccessToken(claims.userId());

        return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "expiresIn", jwtService.getAccessTokenExpirationSeconds()
        ));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout and revoke tokens")
    public ResponseEntity<?> logout(@AuthenticationPrincipal AuthContext auth) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        userService.revokeAllRefreshTokens(auth.getUserId());
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/telegram/upsert")
    @Operation(summary = "Create or update user by Telegram ID (service token only)")
    public ResponseEntity<?> upsertTelegram(
            @Valid @RequestBody UpsertTelegramUserRequest request,
            HttpServletRequest httpRequest
    ) {
        Boolean serviceTokenValidated = (Boolean) httpRequest.getAttribute("serviceTokenValidated");
        if (serviceTokenValidated == null || !serviceTokenValidated) {
            AuthContext auth = getAuthContext(httpRequest);
            if (auth == null || !auth.isServiceToken()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "error", "unauthorized",
                        "message", "Service token required"
                ));
            }
        }

        User user = userService.upsertByTelegramId(request);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "user", Map.of(
                        "id", user.getId().toString(),
                        "telegramUserId", user.getTelegramUserId(),
                        "displayName", user.getDisplayName(),
                        "timezone", user.getTimezone()
                )
        ));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<?> me(@AuthenticationPrincipal AuthContext auth) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        Optional<User> userOpt = userService.findById(auth.getUserId());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "user_not_found"));
        }

        User user = userOpt.get();
        return ResponseEntity.ok(Map.of(
                "id", user.getId().toString(),
                "telegramUserId", user.getTelegramUserId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "displayName", user.getDisplayName(),
                "timezone", user.getTimezone(),
                "createdAt", user.getCreatedAt().toString(),
                "lastLoginAt", user.getLastLoginAt() != null ? user.getLastLoginAt().toString() : null
        ));
    }

    @PatchMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<?> updateMe(
            @AuthenticationPrincipal AuthContext auth,
            @RequestBody Map<String, String> body
    ) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }

        String timezone = body.get("timezone");
        String displayName = body.get("displayName");

        if (timezone != null) {
            userService.updateTimezone(auth.getUserId(), timezone);
        }
        if (displayName != null) {
            userService.updateDisplayName(auth.getUserId(), displayName);
        }

        Optional<User> userOpt = userService.findById(auth.getUserId());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "user_not_found"));
        }

        User user = userOpt.get();
        return ResponseEntity.ok(Map.of(
                "success", true,
                "user", Map.of(
                        "id", user.getId().toString(),
                        "displayName", user.getDisplayName(),
                        "timezone", user.getTimezone()
                )
        ));
    }

    private AuthContext getAuthContext(HttpServletRequest request) {
        Object principal = request.getAttribute("org.springframework.security.core.Authentication");
        if (principal instanceof AuthContext) {
            return (AuthContext) principal;
        }
        return null;
    }
}
