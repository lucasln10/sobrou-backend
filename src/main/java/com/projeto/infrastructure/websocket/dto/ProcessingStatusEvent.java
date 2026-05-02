package com.projeto.infrastructure.websocket.dto;

import com.projeto.domain.user.entity.User;
import com.projeto.infrastructure.websocket.WebSocketEventType;

public record ProcessingStatusEvent(
        User user,
        WebSocketEventType type,
        String message,
        ProcessingPayloadDTO payload
) {}