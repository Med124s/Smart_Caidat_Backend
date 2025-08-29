package net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.repository;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.NotificationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JpaNotificationRepository extends JpaRepository<NotificationEntity, Long> {
    List<NotificationEntity> findByRecipientPublicId(String recipientPublicId);
    Page<NotificationEntity> findByRecipientPublicId(String recipientPublicId, Pageable pageable);
    List<NotificationEntity> findByIsReadFalseAndRecipientPublicId(String recipientPublicId);
    @Modifying
    @Query("UPDATE NotificationEntity n SET n.isRead = true WHERE n.id = :id")
    void markAsRead(@Param("id") Long notificationId);

}