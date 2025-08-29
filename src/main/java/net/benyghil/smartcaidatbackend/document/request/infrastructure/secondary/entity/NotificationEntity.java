package net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Table(name = "notification")
@Entity
public class NotificationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notification_seq")
    @SequenceGenerator(
            name = "notification_seq",
            sequenceName = "notification_sequence",
            allocationSize = 1
    )
    private Long id;
    private String title;
    private String message;
    @Column(name = "recipien_publicId")
    private String recipientPublicId;
    @Column(name = "is_read")
    private boolean isRead;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public NotificationEntity(Long id, String title, String message, String recipientPublicId, boolean isRead, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.recipientPublicId = recipientPublicId;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public NotificationEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRecipientPublicId() {
        return recipientPublicId;
    }

    public void setRecipientPublicId(String recipientPublicId) {
        this.recipientPublicId = recipientPublicId;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NotificationEntity that)) return false;
        return isRead == that.isRead && Objects.equals(title, that.title) && Objects.equals(message, that.message) && Objects.equals(recipientPublicId, that.recipientPublicId) && Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, message, recipientPublicId, isRead, createdAt);
    }
}
