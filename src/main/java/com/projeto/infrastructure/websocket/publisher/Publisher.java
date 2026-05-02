package com.projeto.infrastructure.websocket.publisher;

import com.projeto.infrastructure.websocket.WebSocketEventType;
import com.projeto.infrastructure.websocket.dto.ProcessingPayloadDTO;
import com.projeto.infrastructure.websocket.dto.ProcessingStatusEvent;
import com.projeto.domain.extract.entity.ExtractStatus;
import com.projeto.domain.user.entity.User;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class Publisher {

    private final ApplicationEventPublisher publisher;

    public Publisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishStatus(User user, WebSocketEventType type, String message, ProcessingPayloadDTO payload) {
        publisher.publishEvent(
                new ProcessingStatusEvent(user, type, message, payload)
        );
    }
}
