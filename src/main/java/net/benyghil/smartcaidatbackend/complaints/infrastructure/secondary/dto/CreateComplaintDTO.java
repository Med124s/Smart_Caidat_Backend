package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto;

import java.util.UUID;

public class CreateComplaintDTO {
    private String title;
    private String description;
    private String type;
    private String priority;
    private UUID citizenPublicId;

    public CreateComplaintDTO(String title, String description, String type, String priority, UUID citizenPublicId) {
        this.title = title;
        this.description = description;
        this.type = type;
        this.priority = priority;
        this.citizenPublicId = citizenPublicId;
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

    public UUID getCitizenPublicId() {
        return citizenPublicId;
    }

    public void setCitizenPublicId(UUID citizenPublicId) {
        this.citizenPublicId = citizenPublicId;
    }

    @Override
    public String toString() {
        return "CreateComplaintDTO{" +
                "title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", type='" + type + '\'' +
                ", priority='" + priority + '\'' +
                ", citizenPublicId=" + citizenPublicId +
                '}';
    }
}
