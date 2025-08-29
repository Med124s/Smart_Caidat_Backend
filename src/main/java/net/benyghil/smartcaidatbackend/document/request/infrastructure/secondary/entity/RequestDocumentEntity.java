package net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity;

import jakarta.persistence.*;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.secondary.entity.CitizenEntity;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocumentBuilder;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.*;
import net.benyghil.smartcaidatbackend.shared.jpa.AbstractAuditingEntity;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;
import org.jilt.Builder;
import java.time.Instant;
import java.util.UUID;

@Table(name = "request_document")
@Entity
@Builder
public class RequestDocumentEntity extends AbstractAuditingEntity<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "request_document_seq")
    @SequenceGenerator(name = "request_document_seq", sequenceName = "request_document_sequence", allocationSize = 1)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, columnDefinition = "UUID")
    private UUID publicId;

    @Column(name = "type_document", nullable = false, length = 100)
    private String type;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ERequestDocumentStatus status;

    @Column(name = "motif", length = 255)
    private String motif;

    @Column(name = "date_creation", nullable = false)
    private Instant creationDate;

    @Column(name = "date_validation", nullable = true)
    private Instant validationDate;

    @Column(name = "description",  length = 255)
    private String description;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citoyen_id", nullable = false, foreignKey = @ForeignKey(name = "fk_request_document_citoyen"))
    private CitizenEntity citizen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false, foreignKey = @ForeignKey(name = "fk_request_author"))
    private UserEntity creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validator_id", nullable = true, foreignKey = @ForeignKey(name = "fk_request_validator"))
    private UserEntity validator;

    @Column(name = "last_modified_date")
    private Instant lastModifiedDate;
    @Column(name = "created_date")
    private Instant createdDate;


    public RequestDocumentEntity(Long id, UUID publicId, String type, ERequestDocumentStatus status, String motif,
                                 Instant creationDate, Instant validationDate, String description, CitizenEntity citizen, UserEntity creator,
                                 UserEntity validator, Instant lastModifiedDate, Instant createdDate) {
        this.id = id;
        this.publicId = publicId;
        this.type = type;
        this.status = status;
        this.motif = motif;
        this.creationDate = creationDate;
        this.validationDate = validationDate;
        this.citizen = citizen;
        this.creator = creator;
        this.validator = validator;
        this.lastModifiedDate = lastModifiedDate;
        this.createdDate = createdDate;
        this.description = description;
    }

    public RequestDocumentEntity() {

    }

    public static RequestDocument to(RequestDocumentEntity entity) {
            if (entity == null) {
                return null;
            }
            return RequestDocumentBuilder.requestDocument()
                    .dbId(entity.getId())
                    .publicId(new RequestDocumentPublicId(entity.getPublicId()))
                    .type(new RequestDocumentType(entity.getType()))
                    .status(new RequestDocumentStatus(entity.getStatus()))
                    .motif(new RequestDocumentMotif(entity.getMotif()))
                    .creationDocumentDate(entity.getCreationDate() != null ? new RequestDocumentCreationDate(entity.getCreationDate()) : null)
                    .validationDate(entity.getValidationDate() != null ? new RequestDocumentValidationDate(entity.getValidationDate()) : null)
                    .description(entity.getDescription()!=null ? new RequestDocumentDescription(entity.getDescription()):null)
                    .citizen(entity.getCitizen() != null ? CitizenEntity.to(entity.getCitizen()) : null)          // méthode à définir dans Citizen
                    .creator(entity.getCreator() != null ? UserEntity.toDomain(entity.getCreator()) : null)             // méthode à définir dans User
                    .validator(entity.getValidator() != null ? UserEntity.toDomain(entity.getValidator()) : null)       // idem
                    .build();

//        RequestBuilder requestBuilder = RequestBuilder.request();
//
//        if (requestDocumentEntity.motif != null) {
//            requestBuilder.motif(new RequestDocumentMotif(requestDocumentEntity.getMotif()));
//        }
//        if (requestDocumentEntity.status != null) {
//            requestBuilder.status(new RequestDocumentStatus(requestDocumentEntity.getStatus()));
//        }
//        if (requestDocumentEntity.creationDate != null) {
//            requestBuilder.creationDocumentDate(new RequestDocumentCreationDate(requestDocumentEntity.getCreationDate()));
//        }
//        if (requestDocumentEntity.trackingNumber != null) {
//            requestBuilder.trackingNumber(new RequestDocumentTrackingNumber(requestDocumentEntity.getTrackingNumber()));
//        }
//        if (requestDocumentEntity.citizen != null) {
//            requestBuilder.citizen(CitizenEntity.to(requestDocumentEntity.getCitizen()));
//        }
//        if (requestDocumentEntity.creator != null) {
//            requestBuilder.creator(UserEntity.toDomain(requestDocumentEntity.getCreator()));
//        }
//        return requestBuilder
//                .dbId(requestDocumentEntity.getId())
//                .publicId(new RequestDocumentPublicId(requestDocumentEntity.getPublicId()))
//                .type(new RequestDocumentType(requestDocumentEntity.getType()))
//                .validator(UserEntity.toDomain(requestDocumentEntity.getValidator()))
//                .validationDate(new RequestDocumentValidationDate(requestDocumentEntity.getValidationDate()))
//                .build();
    }





    public static RequestDocumentEntity from(RequestDocument request) {
        return RequestDocumentEntityBuilder.requestDocumentEntity()
                .id(request.getDbId())
                .publicId(request.getPublicId().value())
                .type(request.getType().value())
                .status(ERequestDocumentStatus.valueOf(request.getStatus().value().name()))
                .motif(request.getMotif().value())
                .creationDate(request.getCreationDocumentDate().value())
                .validationDate(request.getValidationDate() != null ? request.getValidationDate().value() : null)
                .description(request.getDescription()!=null ? request.getDescription().value() : null)
                .citizen(CitizenEntity.from(request.getCitizen()))
                .creator(UserEntity.from(request.getCreator()))
                .validator(request.getValidator() != null ? UserEntity.from(request.getValidator()) : null)
                .build();
    }

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public ERequestDocumentStatus getStatus() {
        return status;
    }

    public void setStatus(ERequestDocumentStatus status) {
        this.status = status;
    }



    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Instant creationDate) {
        this.creationDate = creationDate;
    }

    public Instant getValidationDate() {
        return validationDate;
    }

    public void setValidationDate(Instant validationDate) {
        this.validationDate = validationDate;
    }

    public CitizenEntity getCitizen() {
        return citizen;
    }

    public void setCitizen(CitizenEntity citizen) {
        this.citizen = citizen;
    }

    public UserEntity getCreator() {
        return creator;
    }

    public void setCreator(UserEntity creator) {
        this.creator = creator;
    }

    public UserEntity getValidator() {
        return validator;
    }

    public void setValidator(UserEntity validator) {
        this.validator = validator;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public Instant getLastModifiedDate() {
        return lastModifiedDate;
    }

    @Override
    public void setLastModifiedDate(Instant lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    @Override
    public Instant getCreatedDate() {
        return createdDate;
    }

    @Override
    public void setCreatedDate(Instant createdDate) {
        this.createdDate = createdDate;
    }
}
