package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.dto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ArchiveDTO {
    private UUID publicId;                // identifiant unique de l'archive
    private String title;                 // titre de l'archive
    private String description;                 // titre de l'archive
    private UUID categoryPublicId;      // catégorie
    private UUID ownerPublicId;      // catégorie
    private String confidentiality;       // PUBLIC / INTERNE / CONFIDENTIEL
    private String status;                // ACTIF / ARCHIVE / EN_ATTENTE
    private String ownerType;             // USER / CITIZEN / NONE
    private String ownerFirstName;        // prénom du propriétaire
    private String ownerLastName;         // nom du propriétaire
    private String authorFirstName;
    private String authorLastName;
    private LocalDateTime creationDate;       // date de création
    private String storageLocation;       // LOCAL / MINIO / EXTERNE
    private List<DocumentDTO> documents;  // liste des documents liés

    // ⚡ Constructeurs
    public ArchiveDTO() {}

    public ArchiveDTO(UUID publicId, String title, String description, UUID categoryPublicId,
                      UUID ownerPublicId, String confidentiality,
                      String status, String ownerType, String ownerFirstName, String ownerLastName,
                      String authorFirstName,String authorLastName,
                      LocalDateTime creationDate, String storageLocation, List<DocumentDTO> documents) {
        this.publicId = publicId;
        this.title = title;
        this.description = description;
        this.categoryPublicId = categoryPublicId;
        this.ownerPublicId = ownerPublicId;
        this.confidentiality = confidentiality;
        this.status = status;
        this.ownerType = ownerType;
        this.ownerFirstName = ownerFirstName;
        this.ownerLastName = ownerLastName;
        this.authorFirstName = authorFirstName;
        this.authorLastName = authorLastName;
        this.creationDate = creationDate;
        this.storageLocation = storageLocation;
        this.documents = documents;
    }

    // 🔹 Getters / Setters
    public UUID getPublicId() { return publicId; }
    public void setPublicId(UUID publicId) { this.publicId = publicId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public UUID getOwnerPublicId() {
        return ownerPublicId;
    }

    public void setOwnerPublicId(UUID ownerPublicId) {
        this.ownerPublicId = ownerPublicId;
    }

    public UUID getCategoryPublicId() { return categoryPublicId; }
    public void setCategoryPublicId(UUID categoryPublicId) { this.categoryPublicId = categoryPublicId; }

    public String getConfidentiality() { return confidentiality; }
    public void setConfidentiality(String confidentiality) { this.confidentiality = confidentiality; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOwnerType() { return ownerType; }
    public void setOwnerType(String ownerType) { this.ownerType = ownerType; }

    public String getOwnerFirstName() { return ownerFirstName; }
    public void setOwnerFirstName(String ownerFirstName) { this.ownerFirstName = ownerFirstName; }

    public String getOwnerLastName() { return ownerLastName; }
    public void setOwnerLastName(String ownerLastName) { this.ownerLastName = ownerLastName; }

    public String getAuthorFirstName() {
        return authorFirstName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAuthorFirstName(String authorFirstName) {
        this.authorFirstName = authorFirstName;
    }
    public String getAuthorLastName() {
        return authorLastName;
    }
    public void setAuthorLastName(String authorLastName) {
        this.authorLastName = authorLastName;
    }
    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }

    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }

    public List<DocumentDTO> getDocuments() { return documents; }
    public void setDocuments(List<DocumentDTO> documents) { this.documents = documents; }
}
