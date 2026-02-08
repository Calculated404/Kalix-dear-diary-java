package com.kalix.diary.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketBroadcastService {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Broadcast a message to a specific user's topic
     */
    public void broadcastToUser(UUID userId, String type, Object payload) {
        String destination = "/topic/user/" + userId;
        
        Map<String, Object> message = Map.of(
                "type", type,
                "payload", payload,
                "timestamp", System.currentTimeMillis()
        );
        
        log.debug("Broadcasting {} to {}", type, destination);
        messagingTemplate.convertAndSend(destination, message);
    }

    /**
     * Broadcast todo created event
     */
    public void broadcastTodoCreated(UUID userId, Object todo) {
        broadcastToUser(userId, "TODO_CREATED", todo);
    }

    /**
     * Broadcast todo updated event
     */
    public void broadcastTodoUpdated(UUID userId, Object todo) {
        broadcastToUser(userId, "TODO_UPDATED", todo);
    }

    /**
     * Broadcast todo deleted event
     */
    public void broadcastTodoDeleted(UUID userId, UUID todoId) {
        broadcastToUser(userId, "TODO_DELETED", Map.of("id", todoId.toString()));
    }

    /**
     * Broadcast diary entry created event
     */
    public void broadcastDiaryCreated(UUID userId, Object entry) {
        broadcastToUser(userId, "DIARY_CREATED", entry);
    }

    /**
     * Broadcast mood logged event
     */
    public void broadcastMoodLogged(UUID userId, Object mood) {
        broadcastToUser(userId, "MOOD_LOGGED", mood);
    }
}
