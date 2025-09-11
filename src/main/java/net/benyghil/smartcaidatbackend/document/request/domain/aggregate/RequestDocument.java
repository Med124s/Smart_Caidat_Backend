package net.benyghil.smartcaidatbackend.document.request.domain.aggregate;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.*;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import org.jilt.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public class RequestDocument {
    private Long dbId;
    private RequestDocumentPublicId publicId;
    private RequestDocumentType type;
    private RequestDocumentStatus status;
    private RequestDocumentMotif motif;
    private RequestDocumentCreationDate creationDocumentDate;
    private Citizen citizen;
    private User creator;
    private User validator;
    private RequestDocumentUrl documentUrl;
    private RequestDocumentValidationDate validationDate;
    private RequestDocumentDescription description;

    public RequestDocument(Long dbId, RequestDocumentPublicId publicId,
                           RequestDocumentType type, RequestDocumentStatus status,
                           RequestDocumentMotif motif,
                           RequestDocumentCreationDate creationDocumentDate,
                           Citizen citizen, User creator, User validator,
                           RequestDocumentUrl documentUrl,
                           RequestDocumentValidationDate validationDate,
                           RequestDocumentDescription description) {

        this.assertMandatoryField(type,status,creationDocumentDate, citizen, creator);
        this.dbId = dbId;
        this.publicId = publicId;
        this.type = type;
        this.status = status;
        this.motif = motif;
        this.creationDocumentDate = creationDocumentDate;
        this.citizen = citizen;
        this.creator = creator;
        this.validator = validator;
        this.documentUrl = documentUrl;
        this.validationDate = validationDate;
        this.description = description;

    }

    private void assertMandatoryField(RequestDocumentType requestDocumentType,
                                      RequestDocumentStatus requestDocumentStatus,
                                      RequestDocumentCreationDate creationDocumentDate,
                                      Citizen citizen, User creator
                                     ) {
        Assert.notNull("document_type", requestDocumentType);
        Assert.notNull("document_status", requestDocumentStatus);
        Assert.notNull("date_creation_document", creationDocumentDate);
        Assert.notNull("citizen", citizen);
        Assert.notNull("user_creator", creator);
    }

    public void updateFromRequestDocument(RequestDocument requestDocument) {
        this.type = requestDocument.type;
        this.status = requestDocument.status;
        this.motif = requestDocument.motif;
        this.creationDocumentDate = requestDocument.creationDocumentDate;
        this.citizen = requestDocument.citizen;
        this.creator = requestDocument.creator;
        this.validator = requestDocument.validator;
        this.validationDate = requestDocument.validationDate;
        this.documentUrl = requestDocument.documentUrl;
        this.description = requestDocument.getDescription();

    }

    public void updateStatusRequest(RequestDocumentStatus status) {
        this.status = status;
    }

    public void initDefaultFields() {
        this.publicId = new RequestDocumentPublicId(UUID.randomUUID());
        if (this.creationDocumentDate == null) {
            this.creationDocumentDate = new RequestDocumentCreationDate(Instant.now());
        }
        if (this.status == null) {
            this.status = new RequestDocumentStatus(ERequestDocumentStatus.PENDING);
        }
    }

    public Long getDbId() {
        return dbId;
    }

    public void setDbId(Long dbId) {
        this.dbId = dbId;
    }

    public RequestDocumentPublicId getPublicId() {
        return publicId;
    }

    public void setPublicId(RequestDocumentPublicId publicId) {
        this.publicId = publicId;
    }
    public RequestDocumentUrl getDocumentUrl() {
        return documentUrl;
    }

    public void setDocumentUrl(RequestDocumentUrl documentUrl) {
        this.documentUrl = documentUrl;
    }
    public RequestDocumentType getType() {
        return type;
    }

    public void setType(RequestDocumentType type) {
        this.type = type;
    }

    public RequestDocumentStatus getStatus() {
        return status;
    }

    public void setStatus(RequestDocumentStatus status) {
        this.status = status;
    }

    public RequestDocumentMotif getMotif() {
        return motif;
    }

    public void setMotif(RequestDocumentMotif motif) {
        this.motif = motif;
    }

    public RequestDocumentCreationDate getCreationDocumentDate() {
        return creationDocumentDate;
    }

    public void setCreationDocumentDate(RequestDocumentCreationDate creationDocumentDate) {
        this.creationDocumentDate = creationDocumentDate;
    }

    public Citizen getCitizen() {
        return citizen;
    }

    public void setCitizen(Citizen citizen) {
        this.citizen = citizen;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public User getValidator() {
        return validator;
    }

    public void setValidator(User validator) {
        this.validator = validator;
    }

    public RequestDocumentValidationDate getValidationDate() {
        return validationDate;
    }

    public void setValidationDate(RequestDocumentValidationDate validationDate) {
        this.validationDate = validationDate;
    }

    public RequestDocumentDescription getDescription() {
        return description;
    }

    public void setDescription(RequestDocumentDescription description) {
        this.description = description;
    }
}
