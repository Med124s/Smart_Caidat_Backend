package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.annotation.Resource;
import jakarta.persistence.EntityNotFoundException;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.repository.JpaCitizenRepository;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.dto.ArchiveDTO;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.dto.DocumentDTO;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.*;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.repository.JpaUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArchiveService {

    private final JpaArchiveRepository repository;
    private final DocumentService documentService;
    private final JpaUserRepository jpaUserRepository;
    private final JpaCategoryRepository jpaCategoryRepository;
    private final JpaCitizenRepository jpaCitizenRepository;


    @Autowired
    private MinioClient minioClient;
    @Autowired
    private JpaDocumentRepository jpaDocumentRepository;

    public ArchiveService(JpaArchiveRepository repository, DocumentService documentService,
                          JpaUserRepository jpaUserRepository, JpaCategoryRepository jpaCategoryRepository, JpaCitizenRepository jpaCitizenRepository) {
        this.repository = repository;
        this.documentService = documentService;
        this.jpaUserRepository = jpaUserRepository;
        this.jpaCategoryRepository = jpaCategoryRepository;
        this.jpaCitizenRepository = jpaCitizenRepository;
    }

    /** ==================== CREATE ARCHIVE ==================== */
    @Transactional
    public ArchiveDTO createArchive(ArchiveDTO dto, List<MultipartFile> files) throws IOException {
        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("Un archive doit contenir au moins un document");
        }

        System.out.println("************** OWNER TYPE");
        System.out.println(dto.getOwnerType());

        if (dto.getOwnerType() == null) {
            dto.setOwnerType(String.valueOf(EOwnerTypeDocument.NONE));
        }

        ArchiveDocumentEntity archive = new ArchiveDocumentEntity();
        archive.setPublicId(UUID.randomUUID());
        archive.setTitle(dto.getTitle());
        archive.setStatus(EArchiveStatusDocument.valueOf(dto.getStatus()));
        archive.setConfidentiality(EArchiveConfidentiality.valueOf(dto.getConfidentiality()));
        archive.setStorageType(StorageType.valueOf(dto.getStorageLocation()));
        archive.setDescription(dto.getDescription());

        archive.setOwnerType(EOwnerTypeDocument.valueOf(dto.getOwnerType()));
        archive.setCreationDate(LocalDateTime.now());
        // Utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Si Keycloak est bien configuré, on peut caster les détails :
        String email = null;
        if (authentication.getPrincipal() instanceof org.springframework.security.oauth2.jwt.Jwt jwt) {
            email = jwt.getClaim("email");
            System.out.println("email récupéré depuis JWT: " + email);
        }

        if (email == null) {
            throw new RuntimeException("Impossible de récupérer l'email de l'utilisateur connecté");
        }

        UserEntity author = jpaUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur connecté non trouvé"));
        archive.setAuthor(author);

        //Category
        CategoryEntity category = jpaCategoryRepository.findByPublicId(dto.getCategoryPublicId())
                .orElseThrow(() -> new RuntimeException(" Category non trouvé"));
        archive.setCategory(category);

        if (dto.getOwnerType() != null && dto.getOwnerPublicId() != null) {
            try {
                EOwnerTypeDocument ownerType = EOwnerTypeDocument.valueOf(dto.getOwnerType());
                switch (ownerType) {
                    case CITIZEN -> jpaCitizenRepository.findByPublicId(dto.getOwnerPublicId())
                            .ifPresent(archive::setCitizenOwner);
                    default -> System.err.println("OwnerType non géré: {}"+ ownerType);
                }
            } catch (IllegalArgumentException ex) {
                System.err.println("OwnerType invalide reçu: {}"+ dto.getOwnerType());
            }
        }
        // Documents
        for (MultipartFile file : files) {
            String path = storeFile(file, archive.getStorageType());

            DocumentEntity doc = new DocumentEntity();
            doc.setPublicId(UUID.randomUUID());
            doc.setFileName(file.getOriginalFilename());
            doc.setFileTitle(file.getOriginalFilename());
            doc.setMimeType(file.getContentType());
            doc.setStoragePath(path);
            doc.setStorageType(StorageType.valueOf(archive.getStorageType().name()));
            doc.setArchive(archive);
            archive.getDocumentEntities().add(doc);
        }

        repository.save(archive);
        return mapToDTO(archive);
    }

    /** ==================== UPDATE ARCHIVE ==================== */
    @Transactional
    public ArchiveDTO updateArchive(UUID archivePublicId, ArchiveDTO dto, List<MultipartFile> newFiles) {
        ArchiveDocumentEntity existingArchive = repository.findByPublicId(archivePublicId)
                .orElseThrow(() -> new EntityNotFoundException("Archive non trouvée : " + archivePublicId));

        // Champs simples
        if (dto.getTitle() != null) existingArchive.setTitle(dto.getTitle());
        if (dto.getStatus() != null) existingArchive.setStatus(EArchiveStatusDocument.valueOf(dto.getStatus()));
        if (dto.getConfidentiality() != null) existingArchive.setConfidentiality(EArchiveConfidentiality.valueOf(dto.getConfidentiality()));
        if (dto.getStorageLocation() != null) existingArchive.setStorageType(StorageType.valueOf(dto.getStorageLocation()));
        if (dto.getDescription() != null) existingArchive.setDescription(dto.getDescription());

        if (dto.getOwnerType() != null && dto.getOwnerPublicId() != null) {
            try {
                EOwnerTypeDocument ownerType = EOwnerTypeDocument.valueOf(dto.getOwnerType());
                switch (ownerType) {
                    case CITIZEN -> jpaCitizenRepository.findByPublicId(dto.getOwnerPublicId())
                            .ifPresent(existingArchive::setCitizenOwner);
                    default -> System.err.println("OwnerType non géré: {}"+ ownerType);
                }
            } catch (IllegalArgumentException ex) {
                System.err.println("OwnerType invalide reçu: {}"+ dto.getOwnerType());
            }
        }

        // Documents existants
        Iterator<DocumentEntity> it = existingArchive.getDocumentEntities().iterator();
        while (it.hasNext()) {
            DocumentEntity doc = it.next();
            boolean keep = dto.getDocuments().stream()
                    .anyMatch(d -> d.getPublicId() != null && d.getPublicId().equals(doc.getPublicId().toString()));
            if (!keep) {
                deletePhysicalFile(doc);
                it.remove();
            }
        }

        // Mettre à jour documents existants
        for (DocumentDTO docDTO : dto.getDocuments()) {
            if (docDTO.getPublicId() != null) {
                existingArchive.getDocumentEntities().stream()
                        .filter(d -> d.getPublicId().toString().equals(docDTO.getPublicId()))
                        .findFirst()
                        .ifPresent(d -> {
                            d.setFileName(docDTO.getFileName());
                            d.setFileTitle(docDTO.getFileTitle());
                        });
            }
        }

        // Ajouter nouveaux fichiers
        if (newFiles != null && !newFiles.isEmpty()) {
            for (MultipartFile file : newFiles) {
                String path = storeFile(file, existingArchive.getStorageType());
                DocumentEntity newDoc = new DocumentEntity();
                newDoc.setPublicId(UUID.randomUUID());
                newDoc.setFileName(file.getOriginalFilename());
                newDoc.setFileTitle(file.getOriginalFilename());
                newDoc.setMimeType(file.getContentType());
                newDoc.setStoragePath(path);
                newDoc.setArchive(existingArchive);
                newDoc.setStorageType(existingArchive.getStorageType());
                existingArchive.getDocumentEntities().add(newDoc);
            }
        }
        repository.save(existingArchive);
        return mapToDTO(existingArchive);
    }
    /** ==================== FIND METHODS ==================== */
    @Transactional(readOnly = true)
    public Optional<ArchiveDTO> findByPublicId(UUID publicId) {
        return repository.findByPublicId(publicId).map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ArchiveDTO> findByConfidentiality(EArchiveConfidentiality confidentiality, Pageable pageable) {
        return repository.findByConfidentiality(confidentiality, pageable).map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ArchiveDTO> findByCategoryPublicId(UUID categoryPublicId, Pageable pageable) {
        return repository.findByCategoryPublicId(categoryPublicId, pageable).map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ArchiveDTO> search(Pageable pageable, String query) {
        if (query == null || query.isBlank()) return repository.findAll(pageable).map(this::mapToDTO);
        return repository.search(pageable, query).map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ArchiveDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::mapToDTO);
    }

    /** ==================== DELETE METHODS ==================== */
    @Transactional
    public void deleteByPublicId(UUID publicId) {
        repository.findByPublicId(publicId).ifPresent(archive -> {
            archive.getDocumentEntities().forEach(this::deletePhysicalFile);
            repository.delete(archive);
        });
    }

    @Transactional
    public void deleteById(Long id) {
        repository.findById(id).ifPresent(archive -> {
            archive.getDocumentEntities().forEach(this::deletePhysicalFile);
            repository.delete(archive);
        });
    }

    @Transactional
    public void deleteAllByPublicId(List<UUID> publicIds) {
        if (publicIds == null || publicIds.isEmpty()) return;
        List<ArchiveDocumentEntity> archives = repository.findByPublicIdIn(publicIds);
        archives.forEach(a -> a.getDocumentEntities().forEach(this::deletePhysicalFile));
        repository.deleteAllInBatch(archives);
    }

    /** ==================== HELPER METHODS ==================== */
    private ArchiveDTO mapToDTO(ArchiveDocumentEntity archive) {

        List<DocumentDTO> docs = archive.getDocumentEntities().stream().map(d -> {
            DocumentDTO docDTO = new DocumentDTO();
            docDTO.setPublicId(d.getPublicId());
            docDTO.setFileName(d.getFileName());
            docDTO.setFileTitle(d.getFileTitle());
            docDTO.setMimeType(d.getMimeType());
            return docDTO;
        }).collect(Collectors.toList());

        ArchiveDTO dto = new ArchiveDTO();
        dto.setPublicId(archive.getPublicId());
        dto.setTitle(archive.getTitle());
        dto.setCategoryPublicId(archive.getCategory().getPublicId());
        dto.setStatus(archive.getStatus().name());
        dto.setConfidentiality(archive.getConfidentiality().name());
        dto.setStorageLocation(archive.getStorageType().name());
        dto.setOwnerType(archive.getOwnerType().name());
        dto.setDocuments(docs);
        dto.setCreationDate(archive.getCreationDate());

        System.out.println("-------------------------------DTO OWNER TYPE-------------------------------");
        System.out.println(dto.getOwnerType());

        System.out.println("------------------------------- OWNER TYPE-------------------------------");
        System.out.println(EOwnerTypeDocument.CITIZEN);

        if (archive.getOwnerType() == EOwnerTypeDocument.CITIZEN) {
            if (archive.getCitizenOwner() != null
                    && jpaCitizenRepository.findByPublicId(archive.getCitizenOwner().getPublicId()).isPresent()) {
                dto.setOwnerFirstName(archive.getCitizenOwner().getFirstName());
                dto.setOwnerLastName(archive.getCitizenOwner().getLastName());
            } else {
                dto.setOwnerFirstName(null);
                dto.setOwnerLastName(null);
            }
        }
        dto.setAuthorFirstName(archive.getAuthor().getFirstName());
        dto.setAuthorLastName(archive.getAuthor().getLastName());
        return dto;
    }

    private void deletePhysicalFile(DocumentEntity doc) {
        try {
            if (doc.getStoragePath() != null) {
                if (doc.getArchive().getStorageType() == StorageType.LOCAL) {
                    Files.deleteIfExists(Paths.get(doc.getStoragePath()));
                } else if (doc.getArchive().getStorageType() == StorageType.MINIO) {
                    minioClient.removeObject(
                            RemoveObjectArgs.builder()
                                    .bucket("smartcaidat")
                                    .object(doc.getStoragePath())
                                    .build()
                    );
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la suppression du fichier : " + doc.getStoragePath(), e);
        }
    }

    private String storeFile(MultipartFile file, StorageType storageType) {
        try {
            if (storageType == StorageType.LOCAL) {
                Path uploadDir = Paths.get("uploads/");
                Files.createDirectories(uploadDir);
                Path destination = uploadDir.resolve(UUID.randomUUID() + "_" + file.getOriginalFilename());
                Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
                return destination.toString();
            } else if (storageType == StorageType.MINIO) {
                String objectName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket("smartcaidat")
                                .object(objectName)
                                .stream(file.getInputStream(), file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build()
                );
                return objectName;
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l’upload du fichier", e);
        }
        return null;
    }
}
