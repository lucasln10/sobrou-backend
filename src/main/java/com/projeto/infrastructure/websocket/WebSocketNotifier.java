package com.projeto.infrastructure.websocket;


import com.projeto.infrastructure.websocket.dto.WebSocketMessageDTO;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketNotifier {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketNotifier(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyUser(String username, WebSocketMessageDTO payload) {
        messagingTemplate.convertAndSendToUser(
                username,
                "/queue/status",
                payload
        );
    }
}

