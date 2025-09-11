package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.repository;
import jakarta.persistence.EntityNotFoundException;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.repository.JpaCitizenRepository;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.dto.*;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity.ComplaintEntity;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity.EComplaintPriority;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity.EComplaintStatus;
import net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity.EComplaintType;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.RequestDocumentStatus;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.repository.JpaUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ComplaintService {

    private final JpaComplaintRepository repository;
    private final JpaUserRepository jpaUserRepository;
    private final JpaCitizenRepository jpaCitizenRepository;
    private final JpaComplaintRepository jpaComplaintRepository;

    public ComplaintService(JpaComplaintRepository repository,
                            JpaUserRepository jpaUserRepository, JpaCitizenRepository jpaCitizenRepository, JpaComplaintRepository jpaComplaintRepository) {
        this.repository = repository;
        this.jpaUserRepository = jpaUserRepository;
        this.jpaCitizenRepository = jpaCitizenRepository;
        this.jpaComplaintRepository = jpaComplaintRepository;
    }

    /** ==================== CREATE Complaint ==================== */
    @Transactional
    public ComplaintDTO createComplaint(CreateComplaintDTO dto) {

        ComplaintEntity complaint = new ComplaintEntity();
        complaint.setPublicId(UUID.randomUUID());
        complaint.setTitle(dto.getTitle());
        complaint.setStatus(EComplaintStatus.OPEN);
        complaint.setType(EComplaintType.valueOf(dto.getType()));
        complaint.setPriority(EComplaintPriority.valueOf(dto.getPriority()));
        complaint.setDescription(dto.getDescription());

        jpaCitizenRepository.findByPublicId(dto.getCitizenPublicId())
                .ifPresent(complaint::setCitizenOwner);

        complaint.setCreationDate(LocalDateTime.now());
        // Utilisateur connecté
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Si Keycloak est bien configuré, on peut caster les détails :
        String email = null;
        if (authentication.getPrincipal() instanceof org.springframework.security.oauth2.jwt.Jwt jwt) {
            email = jwt.getClaim("email");
            System.out.println("email récupéré depuis JWT: " + email);
        }

        if (email == null) {
            throw new RuntimeException("Impossible de récupérer l'email de l'utilisateur connecté");
        }

        UserEntity author = jpaUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur connecté non trouvé"));
        complaint.setAuthor(author);


        repository.save(complaint);
        return mapToDTO(complaint);
    }

    @Transactional(readOnly = true)
    public long countPendingComplaintsForAdmin() {
        // On suppose que "PENDING" = demandes non traitées

        return jpaComplaintRepository.findByStatus(EComplaintStatus.OPEN, Pageable.unpaged())
                .stream()
                .filter(req -> !req.getAuthor().getAuthorities().stream()
                        .anyMatch(a -> "ROLE_ADMIN".equals(a.getName())))
                .count();
    }

    @Transactional
    public ComplaintDTO updateStatus(UUID publicId, EComplaintStatus newStatus,  UUID validatorId, String reason) {
        ComplaintEntity complaint = repository.findByPublicId(publicId)
                .orElseThrow(() -> new RuntimeException("Réclamation introuvable : " + publicId));

        // Vérifier si l'utilisateur validateur existe
        UserEntity validator = jpaUserRepository.findOneByPublicId(validatorId)
                .orElseThrow(() -> new RuntimeException("Validateur introuvable : " + validatorId));

        // Mettre à jour le statut
        complaint.setValidationDate(LocalDateTime.now());
        complaint.setAssignedTo(validator); // si tu veux garder le validateur dans la réclamation
        if (reason != null) {
            complaint.setReason(reason);
        }
        complaint.setStatus(newStatus);
        repository.save(complaint);

        return mapToDTO(complaint);
    }


    /** ==================== UPDATE ARCHIVE ==================== */
    @Transactional
    public ComplaintDTO updateComplaint(UUID complaintPublicId, UpdateComplaintDTO dto) {
        ComplaintEntity existingCompalint = repository.findByPublicId(complaintPublicId)
                .orElseThrow(() -> new EntityNotFoundException("Complaint non trouvée : " + complaintPublicId));

        // Champs simples
        if (dto.getTitle() != null) existingCompalint.setTitle(dto.getTitle());
        if (dto.getType() != null) existingCompalint.setType(EComplaintType.valueOf(dto.getType()));
        if (dto.getPriority() != null) existingCompalint.setPriority(EComplaintPriority.valueOf(dto.getPriority()));

        if (dto.getStatus() != null) existingCompalint.setStatus(EComplaintStatus.valueOf(dto.getStatus()));
        if (dto.getDescription() != null) existingCompalint.setDescription(dto.getDescription());

        if (dto.getCitizenPublicId()!= null ) {
          CitizenEntity existingCitizen =  jpaCitizenRepository.findByPublicId(dto.getCitizenPublicId()).orElseThrow(()
                  -> new RuntimeException("Citizen non trouvable : " + dto.getCitizenPublicId()));
            existingCompalint.setCitizenOwner(existingCitizen);
        }
        repository.save(existingCompalint);
        return mapToDTO(existingCompalint);
    }


    /** ==================== FIND METHODS ==================== */
    @Transactional(readOnly = true)
    public Optional<ComplaintDTO> findByPublicId(UUID publicId) {
        return repository.findByPublicId(publicId).map(this::mapToDTO);
    }



    @Transactional(readOnly = true)
    public Page<ComplaintDTO> search(Pageable pageable, String query) {
        if (query == null || query.isBlank()) return repository.findAll(pageable).map(this::mapToDTO);
        return repository.search(pageable, query).map(this::mapToDTO);
    }

    @Transactional(readOnly = true)
    public Page<ComplaintDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::mapToDTO);
    }

    /** ==================== DELETE METHODS ==================== */

//    @Transactional
//    public void deleteById(Long id) {
//        repository.findById(id).ifPresent(archive -> {
//            archive.getDocumentEntities().forEach(this::deletePhysicalFile);
//            repository.delete(archive);
//        });
//    }

    @Transactional
    public void deleteAllByPublicId(List<UUID> publicIds) {
        if (publicIds == null || publicIds.isEmpty()) return;
        List<ComplaintEntity> complaintEntities = repository.findByPublicIdIn(publicIds);
        repository.deleteAllInBatch(complaintEntities);
    }

    /** ==================== HELPER METHODS ==================== */
    private ComplaintDTO mapToDTO(ComplaintEntity complaint) {

        ComplaintDTO dto = new ComplaintDTO();

        dto.setPublicId(complaint.getPublicId());
        dto.setTitle(complaint.getTitle());
        dto.setStatus(complaint.getStatus().name());
        dto.setCitizen(CitizenMini.fromEntity(complaint.getCitizenOwner()));
        dto.setDescription(complaint.getDescription());
        dto.setPriority(complaint.getPriority().name());
        dto.setType(complaint.getType().name());
        dto.setValidationDate(complaint.getValidationDate());
        if (complaint.getAssignedTo() != null) {
            dto.setAssignedTo(UserMini.fromEntity(complaint.getAssignedTo()));
        }
        if (complaint.getReason() != null) {
            dto.setReason(complaint.getReason());
        }
        dto.setCreationDate(complaint.getCreationDate());
        if (complaint.getAuthor() != null) {
            dto.setCreatedBy(UserMini.fromEntity(complaint.getAuthor()));
        }
        return dto;
    }

}
