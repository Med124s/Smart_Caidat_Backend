package net.benyghil.smartcaidatbackend.document.request.application;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.repository.RequestRepository;
import net.benyghil.smartcaidatbackend.document.request.domain.service.CertificateService;
import net.benyghil.smartcaidatbackend.document.request.domain.service.DocumentStorageService;
import net.benyghil.smartcaidatbackend.document.request.domain.service.RequestDocumentCRUD;
import net.benyghil.smartcaidatbackend.document.request.domain.service.RequestDocumentRead;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentUrl;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
    private final DocumentStorageService documentStorageService;
    private final CertificateService certificateService;

    public RequestApplicationService(RequestRepository requestRepository, UserRepository userRepository, DocumentStorageService documentStorageService, CertificateService certificateService) {
        this.requestDocumentCRUD =  new RequestDocumentCRUD(requestRepository);
        this.requestDocumentRead = new RequestDocumentRead(requestRepository);
        this.userRepository = userRepository;
        this.documentStorageService = documentStorageService;
        this.certificateService = certificateService;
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

//    @Transactional
//    public RequestDocument updateDocument(UUID requestPublicId, MultipartFile file, boolean clearDocument) throws IOException {
//        Optional<RequestDocument> existingOpt = requestDocumentRead.findByPublicId(requestPublicId);
//        if (existingOpt.isEmpty()) {
//            throw new IllegalArgumentException("Request not found");
//        }
//
//        RequestDocument request = existingOpt.get();
//
//        if (clearDocument) {
//            request.setDocumentUrl(null);
//        } else if (file != null && !file.isEmpty()) {
//            String fileExtension = getFileExtension(file.getOriginalFilename());
//            String fileName = UUID.randomUUID() + "." + fileExtension;
//            Path filePath = Paths.get("uploads/requests", fileName);
//
//            Files.createDirectories(filePath.getParent());
//            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
//
//            request.setDocumentUrl(new RequestDocumentUrl("/uploads/requests/" + fileName));
//        }
//
//        return requestDocumentCRUD.save(request);
//    }

    @Transactional
    public RequestDocument updateDocument(UUID requestPublicId, MultipartFile file, boolean clearDocument) throws IOException {
        Optional<RequestDocument> existingOpt = requestDocumentRead.findByPublicId(requestPublicId);
        if (existingOpt.isEmpty()) {
            throw new IllegalArgumentException("Request not found");
        }

        RequestDocument request = existingOpt.get();
        String uploadDir = "uploads/requests";

        if (clearDocument) {
            request.setDocumentUrl(null);
        } else if (file != null && !file.isEmpty()) {
            String fileExtension = getFileExtension(file.getOriginalFilename());
            String fileName = UUID.randomUUID() + "." + fileExtension;
            Path filePath = Paths.get(uploadDir, fileName);

            Files.createDirectories(filePath.getParent());
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            request.setDocumentUrl(new RequestDocumentUrl("/uploads/requests/" + fileName));
        } else {
            throw new IllegalArgumentException("No file provided and clearDocument is false");
        }

        return requestDocumentCRUD.save(request);
    }


    // helper
    private String getFileExtension(String filename) {
        if (filename == null) return "";
        int index = filename.lastIndexOf('.');
        return (index == -1) ? "" : filename.substring(index + 1);
    }


    @Transactional
    public void deleteRequest(List<UUID> publicIds) {
         requestDocumentCRUD.deleteRequestsByPublicIds(publicIds);
    }
    @Transactional
    public RequestDocument updateRequest(RequestDocument updateRequestDocument) {
        Optional<RequestDocument> existing = requestDocumentRead.findByPublicId(updateRequestDocument.getPublicId().value());
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("ArchiveDocument with publicId " + updateRequestDocument.getPublicId().value() + " not found");
        }
        RequestDocument requestDocument = existing.get();
        requestDocument.updateFromRequestDocument(updateRequestDocument);
        return requestDocumentCRUD.save(requestDocument); // save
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

    @Transactional
    public RequestDocument uploadDocument(UUID requestPublicId, MultipartFile file) throws IOException {
        Optional<RequestDocument> existingOpt = requestDocumentRead.findByPublicId(requestPublicId);
        if (existingOpt.isEmpty()) {
            throw new IllegalArgumentException("Request not found");
        }

        RequestDocument request = existingOpt.get();

        // Vérifier que le document est APPROVED
        if (!request.getStatus().value().name().equals("APPROVED")) {
            throw new IllegalStateException("Document not approved yet");
        }

        // Stockage fichier
        String storedPath = documentStorageService.storeFile(file, requestPublicId.toString());
        // Sauvegarder URL dans RequestDocument
        request.setDocumentUrl(new RequestDocumentUrl(storedPath));

        return requestDocumentCRUD.save(request);
    }

    @Transactional
    public RequestDocument generateAndAttachLifeCertificate(UUID requestPublicId, UUID validatorPublicId) throws IOException {
        var existingOpt = requestDocumentRead.findByPublicId(requestPublicId);
        if (existingOpt.isEmpty()) throw new IllegalArgumentException("Request not found");

        var request = existingOpt.get();

        // Optionnel: ne générer que pour le type CERTIFICAT_DE_VIE
        if (!"CERTIFICAT_VIE".equalsIgnoreCase(request.getType().value())) {
            throw new IllegalStateException("Type de demande incompatible");
        }
        if (request.getStatus() == null || request.getStatus().value() != ERequestDocumentStatus.APPROVED) {
            throw new IllegalStateException("Demande non approuvée");
        }
        if (request.getDocumentUrl() != null && request.getDocumentUrl().value() != null) {
            // déjà généré / attaché
            return request;
        }

        // Générer le PDF
        var citizen = request.getCitizen();
        String verifyUrl = "https://votredomaine.ma/verify?rid=" + request.getPublicId().value(); // à implémenter côté front/back
        byte[] pdf = certificateService.generateLifeCertificate(citizen, request, verifyUrl);

        // Sauvegarder le fichier
        String fileName = request.getPublicId().value() + "-certificat-vie.pdf";
        Path dir = Paths.get("uploads/requests");
        Files.createDirectories(dir);
        Path filePath = dir.resolve(fileName);
        Files.write(filePath, pdf);

        // Attacher l’URL stockée dans la demande
        request.setDocumentUrl(new RequestDocumentUrl("/uploads/requests/" + fileName));

        // Marquer le validateur si fourni
        if (validatorPublicId != null) {
            request.setValidator(User.withPublicId(validatorPublicId, userRepository));
            request.setValidationDate(new RequestDocumentValidationDate(Instant.now()));
        }

        return requestDocumentCRUD.save(request);
    }




}
