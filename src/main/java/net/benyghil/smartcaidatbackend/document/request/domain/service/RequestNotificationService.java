package net.benyghil.smartcaidatbackend.document.request.domain.service;

import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RequestNotificationService {
    private final SimpMessagingTemplate messagingTemplate;

    public RequestNotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyNewRequest(RequestDocument request) {
        messagingTemplate.convertAndSend("/topic/requests", request);
    }
}