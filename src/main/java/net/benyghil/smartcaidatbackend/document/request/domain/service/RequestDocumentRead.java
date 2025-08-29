package net.benyghil.smartcaidatbackend.document.request.domain.service;

import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.repository.RequestRepository;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentPublicId;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPublicId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public class RequestDocumentRead {
    private final RequestRepository requestRepository;

    public RequestDocumentRead(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }
    public Optional<RequestDocument> findByPublicId(UUID publicId){
        return requestRepository.findByPublicId(new RequestDocumentPublicId(publicId));
    }

//    public Page<RequestDocument> findAll(Pageable pageable){
//        return requestRepository.findAll(pageable);
//    }

    public Page<RequestDocument> findAll(Pageable pageable) {
        Pageable sortedByDate = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("creationDocumentDate").descending()
        );
        return requestRepository.findAll(sortedByDate);
    }
    public Page<RequestDocument> findByCitizenPublicId(UUID citizenId, Pageable pageable){
        return requestRepository.findByCitizenPublicId( new CitizenPublicId(citizenId), pageable);
    }
    public Page<RequestDocument> search(String keyword, Pageable pageable){
        if (keyword == null || keyword.trim().isEmpty()) {
            return requestRepository.findAll(pageable);
        }
        return requestRepository.search(keyword, pageable);
    }
    public Page<RequestDocument> findByStatus(RequestDocumentStatus status, Pageable pageable){
        return requestRepository.findByStatus(status, pageable);
    }
    public Page<RequestDocument> findByCreatedAtBetween(LocalDate start, LocalDate end, Pageable pageable){
        return requestRepository.findByCreatedAtBetween(start, end, pageable);
    }
    public Page<RequestDocument> findByAuthorPublicId(UUID authorId, Pageable pageable){
        return requestRepository.findByAuthorPublicId(new UserPublicId(authorId), pageable);
    }
}
