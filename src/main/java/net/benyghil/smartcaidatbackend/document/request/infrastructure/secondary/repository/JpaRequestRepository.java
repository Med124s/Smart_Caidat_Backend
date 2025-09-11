package net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.repository;

import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.RequestDocumentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaRequestRepository extends JpaRepository<RequestDocumentEntity, Long> {

    Optional<RequestDocumentEntity> findByPublicId(UUID publicId);
    Page<RequestDocumentEntity> findByCitizen_PublicId(UUID citizenId, Pageable pageable);
    Page<RequestDocumentEntity> findByStatus(ERequestDocumentStatus status, Pageable pageable);
    Page<RequestDocumentEntity> findByCreationDateBetween(Instant start, Instant end, Pageable pageable);
    Page<RequestDocumentEntity> findByCreator_PublicId(UUID authorId, Pageable pageable);
    @Query("""
    SELECT r FROM RequestDocumentEntity r
    LEFT JOIN r.validator v
    LEFT JOIN r.citizen c
    LEFT JOIN r.creator cr
    WHERE lower(c.cin) LIKE lower(concat('%', :query, '%'))
       OR lower(r.type) LIKE lower(concat('%', :query, '%'))
       OR lower(r.motif) LIKE lower(concat('%', :query, '%'))
       OR lower(r.status) LIKE lower(concat('%', :query, '%'))
       OR lower(r.description) LIKE lower(concat('%', :query, '%'))

""")
    Page<RequestDocumentEntity> search(Pageable pageable, @Param("query") String query);
    List<RequestDocumentEntity> findByPublicIdIn(List<UUID> publicIds);
}
