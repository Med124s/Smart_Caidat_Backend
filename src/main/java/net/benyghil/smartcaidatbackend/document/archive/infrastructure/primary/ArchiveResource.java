package net.benyghil.smartcaidatbackend.document.archive.infrastructure.primary;

import jakarta.servlet.http.HttpServletRequest;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.dto.ArchiveDTO;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.dto.DocumentDTO;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.entity.DocumentEntity;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository.ArchiveService;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository.CategoryService;
import net.benyghil.smartcaidatbackend.document.archive.infrastructure.secondary.repository.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api/archives")
public class ArchiveResource {
    private final ArchiveService archiveService;
    private final DocumentService documentService;

    public ArchiveResource(ArchiveService archiveService, CategoryService categoryService, DocumentService documentService) {
        this.archiveService = archiveService;
        this.documentService = documentService;
    }

    /** ==================== SEARCH ==================== */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> search(Pageable pageable, @RequestParam String keyword) {
        Page<ArchiveDTO> result = archiveService.search(pageable, keyword)
                .map(a -> a); // déjà DTO dans service
        Map<String, Object> response = new HashMap<>();
        response.put("data", result.getContent());
        response.put("currentPage", result.getNumber());
        response.put("totalItems", result.getTotalElements());
        response.put("totalPages", result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    /** ==================== FIND ALL ==================== */
    @GetMapping("/all")
    public ResponseEntity<Page<ArchiveDTO>> findAll(Pageable pageable) {
        Page<ArchiveDTO> all = archiveService.findAll(pageable)
                .map(a -> a); // DTO déjà mappé
        return ResponseEntity.ok(all);
    }

    @GetMapping("/{publicId}/documents/{fileName}/preview")
    public ResponseEntity<Resource> previewDocument(@PathVariable UUID publicId,
                                                    @PathVariable String fileName,
                                                    HttpServletRequest request) {
        Resource file = documentService.getDocumentFile(publicId, fileName);

        // Déterminer automatiquement le content-type
        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(file.getFile().getAbsolutePath());
        } catch (IOException ex) {
            System.out.println("Impossible de déterminer le type du fichier, fallback utilisé.");
        }

        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                // ✅ INLINE → affichage direct
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }

    @GetMapping("/{publicId}/documents/{fileName}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable UUID publicId,
                                                     @PathVariable String fileName,
                                                     HttpServletRequest request) {
        Resource file = documentService.getDocumentFile(publicId, fileName);

        // ✅ محاولة تحديد الـ Content-Type أو fall-back على application/octet-stream
        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(file.getFile().getAbsolutePath());
        } catch (IOException ex) {
            System.out.println("Impossible de déterminer le type du fichier, on utilise le défaut.");
        }
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + file.getFilename() + "\"")
                .body(file);
    }

    /** ==================== FIND BY PUBLIC ID ==================== */
    @GetMapping("/findByPublicId")
    public ResponseEntity<ArchiveDTO> findByPublicId(@RequestParam UUID publicId) {
        return ResponseEntity.of(archiveService.findByPublicId(publicId));
    }

    /** ==================== CREATE ARCHIVE ==================== */
    @PostMapping(value = "/register",consumes = {"multipart/form-data"})
    public ResponseEntity<ArchiveDTO> createArchive(
            @RequestPart("archive") ArchiveDTO archive,
            @RequestPart("files") List<MultipartFile> files
    ) throws IOException {

        if (files == null || files.isEmpty()) {
            System.out.println("File is null or empty");
            return ResponseEntity.badRequest().build();
        }

        ArchiveDTO saved = archiveService.createArchive(archive, files);
        return ResponseEntity.ok(saved);
    }

    /** ==================== UPDATE ARCHIVE ==================== */
    @PutMapping(value = "/{publicId}", consumes = {"multipart/form-data"})
    public ResponseEntity<ArchiveDTO> updateArchive(
            @PathVariable UUID publicId,
            @RequestPart("archive") ArchiveDTO archive,
            @RequestPart(value = "files", required = false) MultipartFile[] files
    ) {

        List<MultipartFile> fileList = files != null ? Arrays.asList(files) : Collections.emptyList();
        ArchiveDTO updated = archiveService.updateArchive(publicId, archive, fileList);
        return ResponseEntity.ok(updated);
    }

    /** ==================== DELETE BY ID ==================== */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArchive(@PathVariable Long id) {
        archiveService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /** ==================== DELETE BY PUBLIC IDS ==================== */
    @DeleteMapping("/bulk")
    public ResponseEntity<List<UUID>> deleteArchivesBulk(@RequestBody List<UUID> publicIds) {
        archiveService.deleteAllByPublicId(publicIds);
        return ResponseEntity.ok(publicIds);
    }

    /** ==================== GET ARCHIVE BY ID ==================== */
    @GetMapping("/{publicId}")
    public ResponseEntity<ArchiveDTO> getArchive(@PathVariable UUID publicId) {
        return archiveService.findByPublicId(publicId)
                .map(a -> archiveService.findByPublicId(a.getPublicId()).orElse(null))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/{publicId}/documents")
    public ResponseEntity<List<DocumentDTO>> getDocuments(@PathVariable UUID publicId) {
        return ResponseEntity.ok(documentService.getDocumentsByArchive(publicId));
    }


}
