package net.benyghil.smartcaidatbackend.document.request.application;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.repository.RequestRepository;
import net.benyghil.smartcaidatbackend.document.request.domain.service.RequestDocumentCRUD;
import net.benyghil.smartcaidatbackend.document.request.domain.service.RequestDocumentRead;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentValidationDate;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import net.benyghil.smartcaidatbackend.user.domain.service.UserCRUD;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.repository.JpaUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RequestApplicationService {

    private final RequestDocumentCRUD requestDocumentCRUD;
    private final RequestDocumentRead requestDocumentRead;
    private final UserRepository userRepository;

    public RequestApplicationService(RequestRepository requestRepository, UserRepository userRepository) {
        this.requestDocumentCRUD =  new RequestDocumentCRUD(requestRepository);
        this.requestDocumentRead = new RequestDocumentRead(requestRepository);
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<RequestDocument> search(String keyword, Pageable pageable) {
        return requestDocumentRead.search(keyword, pageable);
    }

    @Transactional(readOnly = true)
    public Page<RequestDocument> findAll(Pageable pageable) {
        Pageable sortedByDate = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("creationDocumentDate").descending() // tri décroissant par date
        );
        return requestDocumentRead.findAll(sortedByDate);
    }
    @Transactional(readOnly = true)
    public Page<RequestDocument> findByAuthor(UUID authorPublicId, Pageable pageable) {
        return requestDocumentRead.findByAuthorPublicId(authorPublicId, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<RequestDocument> findRequestByPublicId(UUID publicId) {
        return requestDocumentRead.findByPublicId(publicId);
    }

    @Transactional(readOnly = true)
    public Page<RequestDocument> findByCitizenPublicId(UUID citizenPublicId, Pageable pageable) {
        return requestDocumentRead.findByCitizenPublicId(citizenPublicId, pageable);
    }
    @Transactional(readOnly = true)
    public Page<RequestDocument> findByCreatedAtBetween(LocalDate start, LocalDate end, Pageable pageable) {
        return requestDocumentRead.findByCreatedAtBetween(start,end, pageable);
    }

    @Transactional(readOnly = true)
    public Page<RequestDocument> findByStatus(RequestDocumentStatus status, Pageable pageable) {
        return requestDocumentRead.findByStatus(status, pageable);
    }

    @Transactional
    public RequestDocument registerRequest(RequestDocument requestDocument) {
        requestDocument.initDefaultFields();
        return requestDocumentCRUD.save(requestDocument);
    }

    @Transactional
    public void deleteRequest(List<UUID> publicIds) {
         requestDocumentCRUD.deleteCitizensByPublicIds(publicIds);
    }
    @Transactional
    public void updateRequest(RequestDocument updateRequestDocument) {
        Optional<RequestDocument> existing = requestDocumentRead.findByPublicId(updateRequestDocument.getPublicId().value());
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("ArchiveDocument with publicId " + updateRequestDocument.getPublicId().value() + " not found");
        }
        RequestDocument requestDocument = existing.get();
        requestDocument.updateFromRequestDocument(updateRequestDocument);
        System.out.println("{} request saved is:  ");
        System.out.println(requestDocument.getStatus().value());
        requestDocumentCRUD.save(requestDocument); // save
    }

    @Transactional
    public RequestDocument updateRequestStatus(UUID publicId, ERequestDocumentStatus status, UUID validatorPublicId) {
        Optional<RequestDocument> existingOpt = requestDocumentRead.findByPublicId(publicId);
        if (existingOpt.isEmpty()) {
            throw new IllegalArgumentException("Request with publicId " + publicId + " not found");
        }
        RequestDocument request = existingOpt.get();
        request.setStatus(new RequestDocumentStatus(status));

        // set validator
        if (validatorPublicId != null) {
            request.setValidator(User.withPublicId(validatorPublicId, userRepository));
            request.setValidationDate(new RequestDocumentValidationDate(Instant.now()));
        }
        return requestDocumentCRUD.save(request);
    }

    @Transactional(readOnly = true)
    public long countPendingRequestsForAdmin() {
        // On suppose que "PENDING" = demandes non traitées
        return requestDocumentRead.findByStatus(new RequestDocumentStatus(ERequestDocumentStatus.PENDING), Pageable.unpaged())
                .stream()
                .filter(req -> !req.getCreator().getAuthorities().stream()
                        .anyMatch(a -> "ROLE_ADMIN".equals(a.getName().name())))
                .count();
    }

}
