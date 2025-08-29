package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.dto;

import java.io.File;
import java.util.UUID;

public class DocumentDTO {
    private Long id;           // null si nouveau fichier
    private UUID publicId;       // publicId du document
    private String fileName;     // nom stocké
    private String fileTitle;    // titre du fichier
    private String mimeType;     // type MIME : application/pdf, image/png ...
    private String storageType;  // LOCAL / MINIO / EXTERNE
    //private File file;           // pour upload via FormData


    public DocumentDTO() {
    }

    public DocumentDTO(Long id, UUID publicId, String fileName,
                       String fileTitle, String mimeType,
                       String storageType) {
        this.id = id;
        this.publicId = publicId;
        this.fileName = fileName;
        this.fileTitle = fileTitle;
        this.mimeType = mimeType;
        this.storageType = storageType;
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

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

}
