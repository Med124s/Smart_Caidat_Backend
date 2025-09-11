package net.benyghil.smartcaidatbackend.document.request.infrastructure.primary;//package net.benyghil.smartcaidatbackend.document.request.infrastructure.primary;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.primary.RestSearchCitizen;
import net.benyghil.smartcaidatbackend.document.request.application.RequestApplicationService;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocumentBuilder;
import net.benyghil.smartcaidatbackend.document.request.domain.service.CertificateService;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentPublicId;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentType;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentUrl;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/requests")
public class RequestResource {

    private final RequestApplicationService requestApplicationService;
    private final ObjectMapper objectMapper;
    private final CitizenRepository citizenRepository;
    private final UserRepository userRepository;
    private final CertificateService certificateService;
    private final String uploadDir = "uploads/requests";
    private final String basePath = "/path/to/uploads/requests/";

    public RequestResource(RequestApplicationService requestApplicationService,
                           ObjectMapper objectMapper, CitizenRepository citizenRepository, UserRepository userRepository, CertificateService certificateService) {
        this.requestApplicationService = requestApplicationService;
        this.objectMapper = objectMapper;
        this.citizenRepository = citizenRepository;
        this.userRepository = userRepository;
        this.certificateService = certificateService;
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(Pageable pageable, @RequestParam String keyword) {
        Page<RestRequestDocument> result = requestApplicationService.search(keyword, pageable).map(RestRequestDocument::from);
        System.out.println(result.getTotalElements());
        Map<String, Object> response = new HashMap<>();
        response.put("data", result.getContent());
        response.put("currentPage", result.getNumber());
        response.put("totalItems", result.getTotalElements());
        response.put("totalPages", result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> findAll(Pageable pageable) {
        Page<RestRequestDocument> result = requestApplicationService.findAll(pageable).map(RestRequestDocument::from);
        Map<String, Object> response = new HashMap<>();
        response.put("data", result.getContent());
        response.put("currentPage", result.getNumber());
        response.put("totalItems", result.getTotalElements());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/updateByStatus")
    public ResponseEntity<RestRequestDocument> updateStatus(
            @RequestParam UUID publicId,
            @RequestParam ERequestDocumentStatus status,
            @RequestParam UUID validatorId) {

        RequestDocument updated = requestApplicationService.updateRequestStatus(publicId, status, validatorId);
        return ResponseEntity.ok(RestRequestDocument.from(updated));
    }


    @GetMapping("/findByPublicId")
    public ResponseEntity<RestRequestDocument> findByPublicId(@RequestParam UUID publicId) {
        return ResponseEntity.of(requestApplicationService.findRequestByPublicId(publicId).map(RestRequestDocument::from));
    }

    @GetMapping("/findByCitizen")
    public ResponseEntity<Map<String, Object>> findByCitizenPublicId(@RequestParam UUID citizenPublicId, Pageable pageable) {
        System.out.println("CALING findByCitizen ");
        Page<RequestDocument> result = requestApplicationService.findByCitizenPublicId(citizenPublicId, pageable);
        Map<String, Object> response = new HashMap<>();
        response.put("data", result.getContent().stream().map(RestRequestDocument::from).toList());
        response.put("currentPage", result.getNumber());
        response.put("totalItems", result.getTotalElements());
        return ResponseEntity.ok(response);
    }


    @GetMapping("/findByDates")
    public ResponseEntity<Page<RestRequestDocument>> findByCreatedAtBetween(
            @RequestParam LocalDate start,
            @RequestParam LocalDate end,
            Pageable pageable) {
        return ResponseEntity.ok(requestApplicationService.findByCreatedAtBetween(start, end, pageable).map(RestRequestDocument::from));
    }

    @GetMapping("/findByStatus")
    public ResponseEntity<Page<RestRequestDocument>> findByStatus(
            @RequestParam ERequestDocumentStatus status,
            Pageable pageable) {
        RequestDocumentStatus requestStatus = new RequestDocumentStatus(status);
        return ResponseEntity.ok(requestApplicationService.findByStatus(requestStatus, pageable).map(RestRequestDocument::from));
    }

    @PostMapping("/register")
    public ResponseEntity<RestRequestDocument> registerRequest(
            @RequestPart("request") RestRequestDocument requestDocument,
            @RequestPart(value = "file", required = false) MultipartFile file) {

        String documentUrl = null; // ⬅️ déclarer la variable ici

        // Si un fichier est fourni, on peut le sauvegarder
        if (file != null && !file.isEmpty()) {
            try {
                Files.createDirectories(Paths.get(uploadDir));
                String fileExtension = getFileExtension(file.getOriginalFilename());
                String fileName = UUID.randomUUID() + "." + fileExtension;
                Path filePath = Paths.get(uploadDir, fileName);

                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                // Stocker l'URL du fichier dans la demande
                documentUrl = "/api/requests/uploads/requests/" + fileName;

            } catch (IOException e) {
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
        // Convertir DTO
        RequestDocument requestDocument1 = RestRequestDocument.to(
                requestDocument, citizenRepository, userRepository
        );
        // Assigner documentUrl seulement si non null
        if (documentUrl != null) {
            requestDocument1.setDocumentUrl(new RequestDocumentUrl(documentUrl));
        }
        if (requestDocument1.getDocumentUrl() != null) {
            System.out.println(requestDocument1.getDocumentUrl().value());
        } else {
            System.out.println("Pas de document uploadé");
        }

        RequestDocument req =  requestApplicationService.registerRequest(requestDocument1);
        return ResponseEntity.ok(RestRequestDocument.from(req));
    }

    @PostMapping("/uploads/requests/{publicId}")
    public ResponseEntity<RequestDocument> uploadDocumentWithPublicId(
            @PathVariable UUID publicId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        System.out.println("{} ___________ >APPEL UPLOAD FILE HERE ________>");
        RequestDocument updatedRequest = requestApplicationService.uploadDocument(publicId, file);
        return ResponseEntity.ok(updatedRequest);
    }

    @PostMapping("/uploadDocument")
    public ResponseEntity<Map<String, String>> uploadDocument(@RequestParam("file") MultipartFile file) {

        System.out.println("{} ************************* UPLOAD ***********************");
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            // Créer le dossier si n'existe pas
            Files.createDirectories(Paths.get(uploadDir));

            // Générer un nom unique pour le fichier
            String fileExtension = getFileExtension(file.getOriginalFilename());
            String fileName = UUID.randomUUID() + "." + fileExtension;

            Path filePath = Paths.get(uploadDir, fileName);

            // Sauvegarder le fichier
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Retourner l'URL ou chemin relatif
            Map<String, String> response = new HashMap<>();
            response.put("documentUrl", "/uploads/requests/" + fileName); // côté front tu peux concat avec ton baseURL si besoin

            return ResponseEntity.ok(response);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/requests")
    @Transactional
    public ResponseEntity<RequestDocument> createRequest(
            @RequestParam("request") String requestJson,
            @RequestParam(value = "file", required = false) MultipartFile file) throws IOException {

        // Convertir JSON en objet
        RequestDocument request = new ObjectMapper().readValue(requestJson, RequestDocument.class);

        // Si fichier fourni, sauvegarder
        if (file != null && !file.isEmpty()) {
            String fileName = UUID.randomUUID() + "." + getFileExtension(file.getOriginalFilename());
            Files.createDirectories(Paths.get(uploadDir));
            Path filePath = Paths.get(uploadDir, fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            request.setDocumentUrl(new RequestDocumentUrl("/uploads/requests/" + fileName));
        }

        // Sauvegarder la demande dans la DB
        RequestDocument savedRequest = requestApplicationService.registerRequest(request);

        return ResponseEntity.ok(savedRequest);
    }


    // Helper pour récupérer l'extension
    private String getFileExtension(String filename) {
        if (filename == null) return "";
        int index = filename.lastIndexOf('.');
        return (index == -1) ? "" : filename.substring(index + 1);
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<?> deleteRequestsBulk(@RequestBody List<UUID> publicIds) {
        System.out.println("______________ Bulk Delete _________________");
        requestApplicationService.deleteRequest(publicIds);
        return ResponseEntity.ok(publicIds);
    }

//    @PatchMapping("/update")
//    public ResponseEntity<RestRequestDocument> updateRequest(@RequestBody RestRequestDocument updateRequest,) {
//      RestRequestDocument updatedRequest = RestRequestDocument.from(requestApplicationService.updateRequest(RestRequestDocument.to(updateRequest,citizenRepository,userRepository)));
//        return ResponseEntity.ok(updatedRequest);
//    }

    @PatchMapping("/update")
    public ResponseEntity<RestRequestDocument> updateRequest(
            @RequestPart("request") RestRequestDocument requestDocument,
            @RequestPart(value = "file", required = false) MultipartFile file) {

        String documentUrl = null;

        // 📂 Vérifier si un fichier est fourni
        if (file != null && !file.isEmpty()) {
            try {
                Files.createDirectories(Paths.get(uploadDir));
                String fileExtension = getFileExtension(file.getOriginalFilename());
                String fileName = UUID.randomUUID() + "." + fileExtension;
                Path filePath = Paths.get(uploadDir, fileName);

                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                documentUrl = "/api/requests/uploads/requests/" + fileName;
            } catch (IOException e) {
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }

        // 🔄 Convert DTO → Domaine
        RequestDocument domainRequest = RestRequestDocument.to(
                requestDocument, citizenRepository, userRepository
        );

        // ⚡ Récupérer l’ancienne request depuis DB
        RequestDocument existingRequest = requestApplicationService
                .findRequestByPublicId(domainRequest.getPublicId().value())
                .orElseThrow(() -> new RuntimeException("Request not found"));

        // 📌 Si pas de nouveau fichier → garder l’ancien documentUrl
        if (documentUrl != null) {
            domainRequest.setDocumentUrl(new RequestDocumentUrl(documentUrl));
        } else {
            domainRequest.setDocumentUrl(existingRequest.getDocumentUrl());
        }

        // 📝 Mise à jour via service
        RequestDocument updatedDomain = requestApplicationService.updateRequest(domainRequest);

        // 🔙 Retourner DTO
        return ResponseEntity.ok(RestRequestDocument.from(updatedDomain));
    }


    @PatchMapping("/updateDocumentUrl/{publicId}")
    public ResponseEntity<Void> updateRequestByDocumentUrl(@RequestBody RestRequestDocument updateRequest) {
        requestApplicationService.updateRequest(RestRequestDocument.to(updateRequest,citizenRepository,userRepository));
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/{publicId}/document", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity<RestRequestDocument> updateDocument(
            @PathVariable UUID publicId,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "clearDocument", required = false, defaultValue = "false") boolean clearDocument
    ) throws IOException {
        RequestDocument updated = requestApplicationService.updateDocument(publicId, file, clearDocument);
        return ResponseEntity.ok(RestRequestDocument.from(updated));
    }

    @GetMapping("/pending/count")
    public ResponseEntity<Long> countPendingRequests() {
        long count = requestApplicationService.countPendingRequestsForAdmin();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/uploads/requests/{filename:.+}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(filename);
        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(filePath.toUri());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .contentType(Files.probeContentType(filePath) != null
                        ? MediaType.parseMediaType(Files.probeContentType(filePath))
                        : MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @PostMapping("/{publicId}/certificate/generate")
    public ResponseEntity<Map<String, Object>> generateLifeCertificate(
            @PathVariable UUID publicId,
            @RequestParam(required = false) UUID validatorId
    ) throws IOException {
        RequestDocument updated = requestApplicationService.generateAndAttachLifeCertificate(publicId, validatorId);

        Map<String, Object> res = new HashMap<>();
        res.put("publicId", updated.getPublicId().value());
        res.put("documentUrl", updated.getDocumentUrl() != null ? updated.getDocumentUrl().value() : null);
        res.put("status", updated.getStatus().value().name());
        res.put("validationDate", updated.getValidationDate() != null ? updated.getValidationDate().value() : null);
        return ResponseEntity.ok(res);
    }








}

