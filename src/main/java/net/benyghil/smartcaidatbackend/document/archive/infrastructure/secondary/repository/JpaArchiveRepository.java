package net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository;

import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.ArchiveDocumentEntity;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.DocumentEntity;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.EArchiveConfidentiality;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.EArchiveStatusDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaArchiveRepository extends JpaRepository<ArchiveDocumentEntity, Long> {

    Optional<ArchiveDocumentEntity> findByPublicId(UUID publicId);
    Page<ArchiveDocumentEntity> findByStatus(EArchiveStatusDocument status, Pageable pageable);

    // 🔹 Recherche par confidentialité
    Page<ArchiveDocumentEntity> findByConfidentiality(EArchiveConfidentiality confidentiality, Pageable pageable);

    // 🔹 Recherche par catégorie
    Page<ArchiveDocumentEntity> findByCategoryPublicId(UUID categoryPublicId, Pageable pageable);

    @Query("""
    SELECT r FROM ArchiveDocumentEntity r
    LEFT JOIN r.category c
    LEFT JOIN r.author a
    LEFT JOIN r.citizenOwner co
    WHERE lower(r.title) LIKE lower(concat('%', :query, '%'))
       OR lower(r.description) LIKE lower(concat('%', :query, '%'))
       OR (c.name IS NOT NULL AND lower(c.name) LIKE lower(concat('%', :query, '%')))
       OR (a.lastName IS NOT NULL AND lower(a.lastName) LIKE lower(concat('%', :query, '%')))
       OR (co.cin IS NOT NULL AND lower(co.cin) LIKE lower(concat('%', :query, '%')))
""")
    Page<ArchiveDocumentEntity> search(Pageable pageable, @Param("query") String query);

    List<ArchiveDocumentEntity> findByPublicIdIn(List<UUID> publicIds);
}
