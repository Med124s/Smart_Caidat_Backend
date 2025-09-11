package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto;

import java.util.UUID;

public class UpdateComplaintDTO {
    private UUID publicId;
    private String status;
    private String assignedToPublicId;
    private String title;
    private String description;
    private String type;
    private String priority;
    private String reason;
    private UUID citizenPublicId;




    public UpdateComplaintDTO(UUID publicId, String status, String assignedToPublicId, String title, String description, String type, String priority, String reason, UUID citizenPublicId) {
        this.publicId = publicId;
        this.status = status;
        this.assignedToPublicId = assignedToPublicId;
        this.title = title;
        this.description = description;
        this.type = type;
        this.priority = priority;
        this.reason = reason;
        this.citizenPublicId = citizenPublicId;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAssignedToPublicId() {
        return assignedToPublicId;
    }

    public void setAssignedToPublicId(String assignedToPublicId) {
        this.assignedToPublicId = assignedToPublicId;
    }

    public String getTitle() {
        return title;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public UUID getCitizenPublicId() {
        return citizenPublicId;
    }

    public void setCitizenPublicId(UUID citizenPublicId) {
        this.citizenPublicId = citizenPublicId;
    }
}
