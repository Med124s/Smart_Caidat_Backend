package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.dto.DocumentDTO;
import org.springframework.core.io.Resource;
import jakarta.persistence.EntityNotFoundException;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.DocumentEntity;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.StorageType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.swing.text.Document;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    private final JpaDocumentRepository jpaDocumentRepository;
    private final LocalDocumentStorageService localStorage;
    private final MinioDocumentStorageService minioStorage;

    @Value("${storage.type}")
    private StorageType defaultStorage; // LOCAL ou MINIO

    public DocumentService(JpaDocumentRepository jpaDocumentRepository,
                           LocalDocumentStorageService localStorage,
                           MinioDocumentStorageService minioStorage) {
        this.jpaDocumentRepository = jpaDocumentRepository;
        this.localStorage = localStorage;
        this.minioStorage = minioStorage;
    }

    public String saveFile(MultipartFile file, String path, StorageType storageType) throws IOException {
        StorageType type = (storageType != null) ? storageType : defaultStorage;

        return switch (type) {
            case LOCAL -> localStorage.save(file, path);
            case MINIO -> minioStorage.save(file, path);
        };
    }

    public void deleteFile(String path, StorageType storageType) {
        StorageType type = (storageType != null) ? storageType : defaultStorage;

        switch (type) {
            case LOCAL -> localStorage.delete(path);
            case MINIO -> minioStorage.delete(path);
        }
    }

    public Page<DocumentEntity> searchDocuments(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return jpaDocumentRepository.findAll(pageable);
        }
        return jpaDocumentRepository.findByFileTitleContainingIgnoreCase(keyword, pageable);
    }

    public DocumentEntity getDocument(UUID publicId) {
        return jpaDocumentRepository.findByPublicId(publicId)
                .orElseThrow(() -> new RuntimeException("Document non trouvé"));
    }

    // --- Récupération fichier ---
    public Resource getDocumentFile(UUID archivePublicId, String fileName) {
        DocumentEntity doc = jpaDocumentRepository
                .findByArchive_PublicIdAndFileName(archivePublicId, fileName)
                .orElseThrow(() -> new EntityNotFoundException("Document introuvable"));

        return switch (doc.getStorageType()) {
            case LOCAL -> localStorage.getFileAsResource(doc.getStoragePath());
            case MINIO -> minioStorage.getFileAsResource(doc.getStoragePath());
        };
    }
    public DocumentEntity save(DocumentEntity document) {
        return jpaDocumentRepository.save(document);
    }

    public void delete(Long id) {
        jpaDocumentRepository.deleteById(id);
    }

    public List<DocumentDTO> getDocumentsByArchive(UUID archivePublicId) {
       List<DocumentEntity> documentEntity =  jpaDocumentRepository.findByArchive_PublicId(archivePublicId);
        return documentEntity.stream().map(this::convertToDTO).collect(Collectors.toList());

    }

    private DocumentDTO convertToDTO(DocumentEntity doc) {
        return new DocumentDTO(
                doc.getId(),
                doc.getPublicId(),
                doc.getFileName(),
                doc.getFileTitle(),
                doc.getMimeType(),
                doc.getStorageType().name()
        );
    }






}
