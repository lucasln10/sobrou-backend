package com.projeto.infrastructure.websocket.processing;

import com.projeto.infrastructure.websocket.dto.ProcessingStatusEvent;
import com.projeto.infrastructure.websocket.dto.WebSocketMessageDTO;
import com.projeto.infrastructure.websocket.WebSocketNotifier;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ProcessingStatusListener {

    private final WebSocketNotifier notifier;

    public ProcessingStatusListener(WebSocketNotifier notifier) {
        this.notifier = notifier;
    }

    @EventListener
    public void onStatus(ProcessingStatusEvent event) {

        WebSocketMessageDTO wsMessage = new WebSocketMessageDTO(
                event.type().name(),
                event.message(),
                event.payload()
        );


        notifier.notifyUser(event.user().getEmail(), wsMessage);
    }

}


