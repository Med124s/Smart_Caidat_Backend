package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository;

import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.ArchiveDocumentEntity;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.DocumentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaDocumentRepository   extends JpaRepository<DocumentEntity, Long> {
    // Trouver par publicId
    Optional<DocumentEntity> findByPublicId(UUID publicId);

    // Trouver par nom exact
    Optional<DocumentEntity> findByFileName(String fileName);

    // Recherche par titre (avec pagination)
    Page<DocumentEntity> findByFileTitleContainingIgnoreCase(String fileTitle, Pageable pageable);

    // Recherche par mimetype
    Page<DocumentEntity> findByMimeTypeContainingIgnoreCase(String mimeType, Pageable pageable);

    // Recherche par archive (relation ManyToOne)
    Page<DocumentEntity> findByArchive(ArchiveDocumentEntity archive, Pageable pageable);

    // Combiner archive + titre
    Page<DocumentEntity> findByArchiveAndFileTitleContainingIgnoreCase(ArchiveDocumentEntity archive, String fileTitle, Pageable pageable);
    Optional<DocumentEntity> findByArchive_PublicIdAndFileName(UUID archivePublicId, String fileName);
    List<DocumentEntity> findByArchive_PublicId(UUID archivePublicId);

}
