package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity;
import jakarta.persistence.*;
import net.benyghil.smartcaidatbackend.shared.jpa.AbstractAuditingEntity;
import java.util.Objects;
import java.util.UUID;

@Table(name = "document")
@Entity
public class DocumentEntity extends AbstractAuditingEntity<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "document_seq")
    @SequenceGenerator(name = "document_seq", sequenceName = "document_sequence", allocationSize = 1)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, columnDefinition = "UUID")
    private UUID publicId;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_title", nullable = false)
    private String fileTitle;

    @Column(name = "mime_type", nullable = false)
    private String mimeType;

    @Column(name = "storage_type", nullable = false)
    private StorageType storageType;

    @Column(name = "archive_path", nullable = false)
    private String storagePath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "archive_fk", nullable = false)
    private ArchiveDocumentEntity archive;


    public DocumentEntity() {
    }

    public DocumentEntity(Long id, UUID publicId, String fileName,
                          String fileTitle, String mimeType, StorageType storageType,
                          String storagePath, ArchiveDocumentEntity archive) {
        this.id = id;
        this.publicId = publicId;
        this.fileName = fileName;
        this.fileTitle = fileTitle;
        this.mimeType = mimeType;
        this.storageType = storageType;
        this.storagePath = storagePath;
        this.archive = archive;
    }

    public Long getId() {
        return id;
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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileTitle() {
        return fileTitle;
    }

    public void setFileTitle(String fileTitle) {
        this.fileTitle = fileTitle;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public ArchiveDocumentEntity getArchive() {
        return archive;
    }

    public void setArchive(ArchiveDocumentEntity archive) {
        this.archive = archive;
    }

    public StorageType getStorageType() {
        return storageType;
    }

    public void setStorageType(StorageType storageType) {
        this.storageType = storageType;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentEntity that)) return false;
        return Objects.equals(publicId, that.publicId) && Objects.equals(fileName, that.fileName) && Objects.equals(fileTitle, that.fileTitle) && Objects.equals(mimeType, that.mimeType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(publicId, fileName, fileTitle, mimeType);
    }
}
