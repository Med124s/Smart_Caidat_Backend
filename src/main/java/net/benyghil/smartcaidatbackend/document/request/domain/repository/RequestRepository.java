package net.benyghil.smartcaidatbackend.document.request.domain.repository;

import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentPublicId;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPublicId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface RequestRepository {
    RequestDocument save(RequestDocument requestDocument);
    //List<ArchiveDocument> saveAll(List<ArchiveDocument> requests);
    Optional<RequestDocument> findByPublicId(RequestDocumentPublicId publicId);
    Page<RequestDocument> findAll(Pageable pageable);
    Page<RequestDocument> findByCitizenPublicId(CitizenPublicId citizenId, Pageable pageable);
    Page<RequestDocument> search(String keyword, Pageable pageable);
    Page<RequestDocument> findByStatus(RequestDocumentStatus status, Pageable pageable);
    Page<RequestDocument> findByCreatedAtBetween(LocalDate start, LocalDate end, Pageable pageable);
    Page<RequestDocument> findByAuthorPublicId(UserPublicId authorId, Pageable pageable);
    List<RequestDocument> getAllByPublicIds(Set<RequestDocumentPublicId> requestPublicIds);
    void delete(RequestDocument requestDocument);
}
