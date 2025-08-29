package net.benyghil.smartcaidatbackend.document.request.infrastructure.primary;//package net.benyghil.smartcaidatbackend.document.request.infrastructure.primary;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.primary.RestSearchCitizen;
import net.benyghil.smartcaidatbackend.document.request.application.RequestApplicationService;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.service.CertificateService;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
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

    @GetMapping("/requests/{id}/certificate")
    public ResponseEntity<byte[]> generateCertificate(@PathVariable UUID id) throws IOException {
        RequestDocument request = requestApplicationService.findRequestByPublicId(id)
                .orElseThrow(() -> new IllegalArgumentException("Demande introuvable"));

        Citizen citizen = request.getCitizen();
        byte[] pdf = certificateService.generateLifeCertificate(citizen);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificat_vie.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }


    @PostMapping("/register")
    public ResponseEntity<RestRequestDocument> registerRequest(@RequestBody RestRequestDocument requestDocument) {

        System.out.println("REST DATA API SEND OF REQUEST *****************");
//        System.out.println(requestDocument.publicId());
//        System.out.println(requestDocument.type());
//        System.out.println(requestDocument.status());
////        System.out.println(requestDocument.attachments());
//
//        System.out.println(requestDocument.motif());
//        System.out.println(requestDocument.creationDate());
//        System.out.println(requestDocument.citizenPublicId());
//        System.out.println(requestDocument.creatorPublicId());
//        System.out.println(requestDocument.validatorPublicId());
//        System.out.println(requestDocument.validationDate());
//
//        System.out.println("Tracking Number *****");
//        System.out.println(requestDocument.trackingNumber());

        return ResponseEntity.ok(RestRequestDocument.from(requestApplicationService.registerRequest(RestRequestDocument.to(requestDocument,citizenRepository,userRepository))));
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<?> deleteRequestsBulk(@RequestBody List<UUID> publicIds) {
        requestApplicationService.deleteRequest(publicIds);
        return ResponseEntity.ok(publicIds);
    }

    @PatchMapping("/update")
    public ResponseEntity<Void> updateRequest(@RequestBody RestRequestDocument updateRequest) {
        System.out.println("!!!!!!!!!!!!!!!!!!!!! update");
        requestApplicationService.updateRequest(RestRequestDocument.to(updateRequest,citizenRepository,userRepository));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pending/count")
    public ResponseEntity<Long> countPendingRequests() {
        long count = requestApplicationService.countPendingRequestsForAdmin();
        return ResponseEntity.ok(count);
    }


}

