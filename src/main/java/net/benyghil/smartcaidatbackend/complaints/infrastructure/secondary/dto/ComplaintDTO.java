package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ComplaintDTO {
    private UUID publicId;
    private String type;
    private String title;
    private String priority;
    private String description;
    private UserMini assignedTo;
    private UserMini createdBy;
    private CitizenMini citizen;
    private String status;
    private String reason;
    private LocalDateTime creationDate;
    private LocalDateTime validationDate;

    // ⚡ Constructeurs
    public ComplaintDTO() {}

    public ComplaintDTO(UUID publicId, String type, String title, String priority, String description,
                        UserMini assignedTo, UserMini createdBy, CitizenMini citizen, String status,
                        String reason,LocalDateTime creationDate, LocalDateTime validationDate) {
        this.publicId = publicId;
        this.type = type;
        this.title = title;
        this.priority = priority;
        this.description = description;
        this.assignedTo = assignedTo;
        this.createdBy = createdBy;
        this.citizen = citizen;
        this.status = status;
        this.reason = reason;
        this.creationDate = creationDate;
        this.validationDate = validationDate;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UserMini getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(UserMini assignedTo) {
        this.assignedTo = assignedTo;
    }

    public UserMini getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserMini createdBy) {
        this.createdBy = createdBy;
    }

    public CitizenMini getCitizen() {
        return citizen;
    }

    public void setCitizen(CitizenMini citizen) {
        this.citizen = citizen;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public LocalDateTime getValidationDate() {
        return validationDate;
    }

    public void setValidationDate(LocalDateTime validationDate) {
        this.validationDate = validationDate;
    }

    @Override
    public String toString() {
        return "ComplaintDTO{" +
                "publicId=" + publicId +
                ", type='" + type + '\'' +
                ", title='" + title + '\'' +
                ", priority='" + priority + '\'' +
                ", description='" + description + '\'' +
                ", assignedTo=" + assignedTo +
                ", createdBy=" + createdBy +
                ", citizen=" + citizen +
                ", status='" + status + '\'' +
                ", reason='" + reason + '\'' +
                ", creationDate=" + creationDate +
                ", validationDate=" + validationDate +
                '}';
    }
}
