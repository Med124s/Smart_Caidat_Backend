package net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.repository;


import jakarta.transaction.Transactional;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.NotificationEntity;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.repository.JpaNotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final JpaNotificationRepository notificationRepository;

    public NotificationService(JpaNotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Créer une nouvelle notification
     */
    public NotificationEntity createNotification(String title, String message, String recipientPublicId) {
        NotificationEntity notification = new NotificationEntity();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRecipientPublicId(recipientPublicId);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        return notificationRepository.save(notification);
    }
    /**
     * Récupérer toutes les notifications d’un utilisateur
     */
    public List<NotificationEntity> getNotifications(String recipientPublicId) {
        return notificationRepository.findByRecipientPublicId(recipientPublicId);
    }

    /**
     * Récupérer toutes les notifications d’un utilisateur (paginer)
     */
    public Page<NotificationEntity> getNotifications(String recipientPublicId, Pageable pageable) {
        return notificationRepository.findByRecipientPublicId(recipientPublicId, pageable);
    }

    /**
     * Récupérer les notifications non lues d’un utilisateur
     */
    public List<NotificationEntity> getUnreadNotifications(String recipientPublicId) {
        return notificationRepository.findByIsReadFalseAndRecipientPublicId(recipientPublicId);
    }

    /**
     * Marquer une notification comme lue
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    /**
     * Supprimer une notification
     */
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }
}
