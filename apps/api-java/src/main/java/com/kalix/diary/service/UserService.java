package com.kalix.diary.service;

import com.kalix.diary.dto.request.UpsertTelegramUserRequest;
import com.kalix.diary.entity.LoginCode;
import com.kalix.diary.entity.RefreshToken;
import com.kalix.diary.entity.User;
import com.kalix.diary.repository.LoginCodeRepository;
import com.kalix.diary.repository.RefreshTokenRepository;
import com.kalix.diary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final LoginCodeRepository loginCodeRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.default-timezone}")
    private String defaultTimezone;

    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByTelegramId(Long telegramUserId) {
        return userRepository.findByTelegramUserId(telegramUserId);
    }

    @Transactional
    public User createByEmail(String email, String password, String displayName) {
        if (userRepository.existsByEmail(email)) {
            return null;
        }

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .displayName(displayName)
                .timezone(defaultTimezone)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public User upsertByTelegramId(UpsertTelegramUserRequest request) {
        Optional<User> existing = userRepository.findByTelegramUserId(request.getTelegramUserId());

        if (existing.isPresent()) {
            User user = existing.get();
            if (request.getUsername() != null) {
                user.setUsername(request.getUsername());
            }
            if (request.getDisplayName() != null) {
                user.setDisplayName(request.getDisplayName());
            }
            return userRepository.save(user);
        }

        User user = User.builder()
                .telegramUserId(request.getTelegramUserId())
                .username(request.getUsername())
                .displayName(request.getDisplayName())
                .timezone(defaultTimezone)
                .build();

        return userRepository.save(user);
    }

    public Optional<User> verifyPassword(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty() || userOpt.get().getPasswordHash() == null) {
            return Optional.empty();
        }

        User user = userOpt.get();
        if (passwordEncoder.matches(password, user.getPasswordHash())) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    @Transactional
    public Optional<User> verifyLoginCode(String code) {
        Optional<LoginCode> loginCodeOpt = loginCodeRepository.findValidByCode(code, Instant.now());
        if (loginCodeOpt.isEmpty()) {
            return Optional.empty();
        }

        LoginCode loginCode = loginCodeOpt.get();
        loginCodeRepository.markAsUsed(loginCode.getId(), Instant.now());

        return userRepository.findById(loginCode.getUserId());
    }

    @Transactional
    public String createLoginCode(UUID userId) {
        String code = String.format("%06d", new Random().nextInt(1000000));
        Instant expiresAt = Instant.now().plusSeconds(10 * 60); // 10 minutes

        LoginCode loginCode = LoginCode.builder()
                .userId(userId)
                .code(code)
                .expiresAt(expiresAt)
                .build();

        loginCodeRepository.save(loginCode);
        return code;
    }

    @Transactional
    public void storeRefreshToken(UUID userId, String token, long expiresInSeconds) {
        String tokenHash = hashToken(token);
        Instant expiresAt = Instant.now().plusSeconds(expiresInSeconds);

        RefreshToken refreshToken = RefreshToken.builder()
                .userId(userId)
                .tokenHash(tokenHash)
                .expiresAt(expiresAt)
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    public boolean verifyRefreshToken(UUID userId, String token) {
        String tokenHash = hashToken(token);
        return refreshTokenRepository
                .findValidByUserIdAndTokenHash(userId, tokenHash, Instant.now())
                .isPresent();
    }

    @Transactional
    public void revokeAllRefreshTokens(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId, Instant.now());
    }

    @Transactional
    public void updateLastLogin(UUID userId) {
        userRepository.updateLastLoginAt(userId, Instant.now());
    }

    @Transactional
    public void updateTimezone(UUID userId, String timezone) {
        userRepository.updateTimezone(userId, timezone);
    }

    @Transactional
    public void updateDisplayName(UUID userId, String displayName) {
        userRepository.updateDisplayName(userId, displayName);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
