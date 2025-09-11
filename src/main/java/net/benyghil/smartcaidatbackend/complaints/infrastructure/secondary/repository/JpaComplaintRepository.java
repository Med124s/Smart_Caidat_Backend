package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.repository;

import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity.ComplaintEntity;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity.EComplaintStatus;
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
public interface JpaComplaintRepository extends JpaRepository<ComplaintEntity, Long> {

    Optional<ComplaintEntity> findByPublicId(UUID publicId);
    Page<ComplaintEntity> findByStatus(EComplaintStatus status, Pageable pageable);

    @Query("""
    SELECT c FROM ComplaintEntity c
    LEFT JOIN c.author a
    LEFT JOIN c.citizenOwner co
    WHERE lower(c.title) LIKE lower(concat('%', :query, '%'))
       OR lower(c.description) LIKE lower(concat('%', :query, '%'))
       OR (a.firstName IS NOT NULL AND lower(a.lastName) LIKE lower(concat('%', :query, '%')))
       OR (co.cin IS NOT NULL AND lower(co.cin) LIKE lower(concat('%', :query, '%')))
""")
    Page<ComplaintEntity> search(Pageable pageable, @Param("query") String query);

    List<ComplaintEntity> findByPublicIdIn(List<UUID> publicIds);
}
