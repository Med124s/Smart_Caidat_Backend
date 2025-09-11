package net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.repository;

import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.repository.RequestRepository;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentPublicId;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.RequestDocumentEntity;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPublicId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class SpringDataRequestDocRepository implements RequestRepository {

    private final JpaRequestRepository jpaRequestRepository;

    public SpringDataRequestDocRepository(JpaRequestRepository jpaRequestRepository) {
        this.jpaRequestRepository = jpaRequestRepository;
    }

    @Override
    public RequestDocument save(RequestDocument requestDocument) {
        return RequestDocumentEntity.to(jpaRequestRepository.save(RequestDocumentEntity.from(requestDocument)));
    }

    @Override
    public Optional<RequestDocument> findByPublicId(RequestDocumentPublicId publicId) {
       return jpaRequestRepository.findByPublicId(publicId.value()).map(RequestDocumentEntity::to);
    }

    @Override
    public Page<RequestDocument> findAll(Pageable pageable) {
        return jpaRequestRepository.findAll(pageable)
                .map(RequestDocumentEntity::to);
    }

    @Override
    public Page<RequestDocument> findByCitizenPublicId(CitizenPublicId citizenId, Pageable pageable) {
        return jpaRequestRepository.findByCitizen_PublicId(citizenId.value(), pageable)
                .map(RequestDocumentEntity::to);
    }

    @Override
    public Page<RequestDocument> search(String query, Pageable pageable) {
        System.out.println("_______________ FROM JPA REPOSTIROY SEARCH _______________");
        return jpaRequestRepository.search(pageable, query).map(RequestDocumentEntity::to);
    }

    @Override
    public Page<RequestDocument> findByStatus(RequestDocumentStatus status, Pageable pageable) {
        return jpaRequestRepository.findByStatus(status.value(), pageable)
                .map(RequestDocumentEntity::to);
    }


    @Override
    public Page<RequestDocument> findByCreatedAtBetween(LocalDate start, LocalDate end, Pageable pageable) {
        return jpaRequestRepository.findByCreationDateBetween(
                        start.atStartOfDay().toInstant(ZoneOffset.UTC),
                        end.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC),
                        pageable)
                .map(RequestDocumentEntity::to);
    }

    @Override
    public Page<RequestDocument> findByAuthorPublicId(UserPublicId authorId, Pageable pageable) {
        return jpaRequestRepository.findByCreator_PublicId(authorId.value(), pageable)
                .map(RequestDocumentEntity::to);
    }

    @Override
    public List<RequestDocument> getAllByPublicIds(Set<RequestDocumentPublicId> requestPublicIds) {
        List<UUID> uuids = requestPublicIds.stream()
                .map(RequestDocumentPublicId::value)
                .toList();

        return jpaRequestRepository
                .findByPublicIdIn(uuids)
                .stream()
                .map(RequestDocumentEntity::to)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(RequestDocument requestDocument) {
        jpaRequestRepository.delete(RequestDocumentEntity.from(requestDocument));
    }

}
