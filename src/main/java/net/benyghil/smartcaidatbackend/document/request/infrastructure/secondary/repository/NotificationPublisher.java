package net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.repository;

import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.NotificationEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
@Service
public class NotificationPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendNotificationToUser(NotificationEntity notification) {
        // /topic/notifications.<recipientPublicId> permet de cibler un utilisateur
        messagingTemplate.convertAndSend(
                "/topic/notifications." + notification.getRecipientPublicId(),
                notification
        );
    }
}
