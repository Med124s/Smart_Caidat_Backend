package net.benyghil.smartcaidatbackend.complaints.infrastructure.primary;

import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto.CreateComplaintDTO;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto.UpdateComplaintDTO;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity.EComplaintStatus;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.repository.ComplaintService;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto.ComplaintDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintResource {
    private final ComplaintService complaintService;

    public ComplaintResource(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    /** ==================== SEARCH ==================== */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(Pageable pageable, @RequestParam String keyword) {
        Page<ComplaintDTO> result = complaintService.search(pageable, keyword)
                .map(a -> a); // déjà DTO dans service

        System.out.println(result.getContent());
        Map<String, Object> response = new HashMap<>();
        response.put("data", result.getContent());
        response.put("currentPage", result.getNumber());
        response.put("totalItems", result.getTotalElements());
        response.put("totalPages", result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    /** ==================== UPDATE STATUS ==================== */
    @PatchMapping("/updateByStatus")
    public ResponseEntity<ComplaintDTO> updateStatus(
            @RequestParam UUID publicId,
            @RequestParam EComplaintStatus status,
            @RequestParam UUID validatorId,
            @RequestParam(required = false) String reason

    ) {
        ComplaintDTO updated = complaintService.updateStatus(publicId, status, validatorId, reason);
        return ResponseEntity.ok(updated);
    }

    /** ==================== FIND ALL ==================== */
    @GetMapping("/all")
    public ResponseEntity<Page<ComplaintDTO>> findAll(Pageable pageable) {
        Page<ComplaintDTO> all = complaintService.findAll(pageable)
                .map(a -> a); // DTO déjà mappé
        return ResponseEntity.ok(all);
    }


    /** ==================== FIND BY PUBLIC ID ==================== */
    @GetMapping("/findByPublicId")
    public ResponseEntity<ComplaintDTO> findByPublicId(@RequestParam UUID publicId) {
        return ResponseEntity.of(complaintService.findByPublicId(publicId));
    }

    /** ==================== CREATE Complaint ==================== */
    @PostMapping(value = "/register")
    public ResponseEntity<ComplaintDTO> createComplaint(
           @RequestBody CreateComplaintDTO createComplaintDTO
    ) {

        System.out.println(createComplaintDTO);
        ComplaintDTO saved = complaintService.createComplaint(createComplaintDTO);
        return ResponseEntity.ok(saved);
    }

    /** ==================== UPDATE complaint ==================== */
    @PatchMapping(value = "/update/{publicId}")
    public ResponseEntity<ComplaintDTO> updateComplaint(
            @PathVariable UUID publicId,
            @RequestBody UpdateComplaintDTO complaint
    ) {

        ComplaintDTO updated = complaintService.updateComplaint(publicId, complaint);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/pending/count")
    public ResponseEntity<Long> countPendingRequests() {
        long count = complaintService.countPendingComplaintsForAdmin();
        return ResponseEntity.ok(count);
    }

    /** ==================== DELETE BY ID ==================== */
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteCompalint(@PathVariable Long id) {
//        complaintService.deleteById(id);
//        return ResponseEntity.noContent().build();
//    }

    /** ==================== DELETE BY PUBLIC IDS ==================== */
    @DeleteMapping("/bulk")
    public ResponseEntity<List<UUID>> deleteComplaintsBulk(@RequestBody List<UUID> publicIds) {
        complaintService.deleteAllByPublicId(publicIds);
        return ResponseEntity.ok(publicIds);
    }

    /** ==================== GET Complaint BY ID ==================== */
    @GetMapping("/{publicId}")
    public ResponseEntity<ComplaintDTO> getComplaint(@PathVariable UUID publicId) {
        return complaintService.findByPublicId(publicId)
                .map(a -> complaintService.findByPublicId(a.getPublicId()).orElse(null))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
