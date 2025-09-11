package net.benyghil.smartcaidatbackend.document.request.domain.service;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.repository.RequestRepository;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentPublicId;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentValidationDate;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.NotificationEntity;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class RequestDocumentCRUD {

    private final RequestRepository requestRepository;
    //private final NotificationPublisher notificationPublisher;

    public RequestDocumentCRUD(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
        //this.notificationPublisher = notificationPublisher;
    }
    public RequestDocument save(RequestDocument requestDocument) {
        if (requestDocument.getStatus().value() == ERequestDocumentStatus.APPROVED
                && requestDocument.getCreator() != null
                && requestDocument.getCreator()
                .getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getName().name()))
        ) {
            requestDocument.setValidationDate(new RequestDocumentValidationDate(Instant.now()));
            requestDocument.setValidator(requestDocument.getCreator());
        }
        return requestRepository.save(requestDocument);
    }

    public void deleteRequestsByPublicIds(List<UUID> publicIds) {
        Assert.notNull("publicIds", publicIds);
        Set<RequestDocumentPublicId> requestDocumentPublicIds = publicIds.stream()
                .map(RequestDocumentPublicId::new)
                .collect(Collectors.toSet());
        List<RequestDocument> requestDocuments = requestRepository.getAllByPublicIds(requestDocumentPublicIds);
        for (RequestDocument requestDocument : requestDocuments) {
            requestRepository.delete(requestDocument);
        }
    }

    public RequestDocument createRequest(RequestDocument request) {
        // Sauvegarde la demande
        RequestDocument savedRequest = requestRepository.save(request);

        // Crée une notification pour l'admin
        NotificationEntity notif = new NotificationEntity();
        notif.setTitle("Nouvelle demande");
        notif.setMessage("Une nouvelle demande de type " + request.getType().value() + " a été créée.");
        notif.setRecipientPublicId("admin-public-id"); // ici tu mets le publicId de l'admin ou tous les admins
        notif.setRead(false);
        notif.setCreatedAt(LocalDateTime.now());

        //notificationPublisher.sendNotificationToUser(notif);

        return savedRequest;
    }

    public RequestDocument updateStatus(RequestDocument requestDocument, ERequestDocumentStatus newStatus, User validator) {
        requestDocument.setStatus(new RequestDocumentStatus(newStatus));

        if (newStatus == ERequestDocumentStatus.APPROVED || newStatus == ERequestDocumentStatus.REJECTED) {
            requestDocument.setValidator(validator);
            requestDocument.setValidationDate(new RequestDocumentValidationDate(Instant.now()));
        }
        return requestRepository.save(requestDocument);
    }
}
