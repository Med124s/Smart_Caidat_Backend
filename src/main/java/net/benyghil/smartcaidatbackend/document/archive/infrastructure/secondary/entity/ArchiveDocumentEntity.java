package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import net.benyghil.smartcaidatbackend.shared.jpa.AbstractAuditingEntity;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;
import java.time.LocalDateTime;
import java.util.*;

@Table(name = "archive_document")
@Entity
public class ArchiveDocumentEntity extends AbstractAuditingEntity<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "archive_document_seq")
    @SequenceGenerator(name = "archive_document_seq", sequenceName = "archive_document_sequence", allocationSize = 1)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, columnDefinition = "UUID")
    private UUID publicId;

    @Column(name = "title_document", nullable = false, length = 100)
    private String title;

    @Column(name = "status", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private EArchiveStatusDocument status;

    @Column(name = "description")
    private String description;

    @Column(name = "owner_type")
    @Enumerated(EnumType.STRING)
    private EOwnerTypeDocument ownerType;

    @Column(name = "confidentiality")
    @Enumerated(EnumType.STRING)
    private EArchiveConfidentiality confidentiality;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime creationDate;

    @ManyToOne
    @JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_category"))
    private CategoryEntity category;

    @Column(name = "storage_location", nullable = false)
    @Enumerated(EnumType.STRING)
    private StorageType storageType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_owner_id", foreignKey = @ForeignKey(name = "fk_archive_citizen_owner"))
    @org.hibernate.annotations.NotFound(action = org.hibernate.annotations.NotFoundAction.IGNORE)
    private CitizenEntity citizenOwner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false, foreignKey = @ForeignKey(name = "fk_archive_author"))
    private UserEntity author;

    @OneToMany(
            mappedBy = "archive",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @NotEmpty(message = "Un archive doit contenir au moins un document")
    private List<DocumentEntity> documents = new ArrayList<>();

    public ArchiveDocumentEntity() {
    }
    public ArchiveDocumentEntity(Long id, UUID publicId, String title,
                                 EArchiveStatusDocument status, String description,
                                 EOwnerTypeDocument ownerType, EArchiveConfidentiality confidentiality,
                                 LocalDateTime creationDate, CategoryEntity category, StorageType storageType,
                                 CitizenEntity citizenOwner, UserEntity author,
                                List<DocumentEntity> documents) {
        this.id = id;
        this.publicId = publicId;
        this.title = title;
        this.status = status;
        this.description = description;
        this.ownerType = ownerType;
        this.confidentiality = confidentiality;
        this.creationDate = creationDate;
        this.category = category;
        this.storageType = storageType;
        this.citizenOwner = citizenOwner;
        this.author = author;
        this.documents = documents;
    }

    @Override
    public Long getId() {
        return 0L;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public EArchiveStatusDocument getStatus() {
        return status;
    }

    public void setStatus(EArchiveStatusDocument status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EOwnerTypeDocument getOwnerType() {
        return ownerType;
    }

    public void setOwnerType(EOwnerTypeDocument ownerType) {
        this.ownerType = ownerType;
    }

    public EArchiveConfidentiality getConfidentiality() {
        return confidentiality;
    }

    public void setConfidentiality(EArchiveConfidentiality confidentiality) {
        this.confidentiality = confidentiality;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public CategoryEntity getCategory() {
        return category;
    }

    public void setCategory(CategoryEntity category) {
        this.category = category;
    }

    public StorageType getStorageType() {
        return storageType;
    }

    public void setStorageType(StorageType storageType) {
        this.storageType = storageType;
    }

    public CitizenEntity getCitizenOwner() {
        return citizenOwner;
    }

    public void setCitizenOwner(CitizenEntity citizenOwner) {
        this.citizenOwner = citizenOwner;
    }

    public UserEntity getAuthor() {
        return author;
    }

    public void setAuthor(UserEntity author) {
        this.author = author;
    }

    public List<DocumentEntity> getDocumentEntities() {
        return documents;
    }

    public void setDocumentEntities(List<DocumentEntity> documents) {
        this.documents = documents;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ArchiveDocumentEntity that)) return false;
        return Objects.equals(publicId, that.publicId) && Objects.equals(title, that.title) && status == that.status && Objects.equals(description, that.description) && storageType == that.storageType
                && Objects.equals(citizenOwner, that.citizenOwner)
                && Objects.equals(author, that.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(publicId, title, status, description, storageType, author);
    }
}
