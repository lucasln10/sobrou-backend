package com.projeto.infrastructure.websocket.dto;

public record WebSocketMessageDTO(
        String type,
        String message,
        Object payload
) {}

