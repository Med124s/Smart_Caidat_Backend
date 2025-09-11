package net.benyghil.smartcaidatbackend.document.request.infrastructure.primary;
import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocument;
import net.benyghil.smartcaidatbackend.document.request.domain.aggregate.RequestDocumentBuilder;
import net.benyghil.smartcaidatbackend.document.request.domain.vo.*;
import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import org.jilt.Builder;
import java.time.Instant;
import java.util.UUID;

@Builder
public record RestRequestDocument(
        UUID publicId,
        String type,
        RequestDocumentStatus status,
        String motif,
        Instant creationDate,
        UUID citizenPublicId,
        String citizenCin,
        UUID creatorPublicId,
        String creatorFullName,
        UUID validatorPublicId,
        String documentUrl,
        Instant validationDate,
        String description
)
{


    public static RestRequestDocument from(RequestDocument requestDocument) {
        if (requestDocument == null) {
            return null;
        }

        return RestRequestDocumentBuilder.restRequestDocument()
                .publicId(requestDocument.getPublicId() != null ? requestDocument.getPublicId().value() : null)
                .type(requestDocument.getType() != null ? requestDocument.getType().value() : null)
                .status(requestDocument.getStatus() != null ? requestDocument.getStatus() : new RequestDocumentStatus(ERequestDocumentStatus.PENDING))
                .motif(requestDocument.getMotif() != null ? requestDocument.getMotif().value() : null)
                .creationDate(requestDocument.getCreationDocumentDate() != null
                        ? requestDocument.getCreationDocumentDate().value()
                        : Instant.now())
                .citizenPublicId(requestDocument.getCitizen() != null ? requestDocument.getCitizen().getPublicId().value() : null)
                .citizenCin(requestDocument.getCitizen() != null ? requestDocument.getCitizen().getCin().value() : null)
                .creatorPublicId(requestDocument.getCreator() != null ? requestDocument.getCreator().getUserPublicId().value() : null)
                .creatorFullName(requestDocument.getCreator() != null ? requestDocument.getCreator().getLastName().value() + " " + requestDocument.getCreator().getFirstname().value() : null)
                .validatorPublicId(requestDocument.getValidator() != null ? requestDocument.getValidator().getUserPublicId().value() : null)
                .documentUrl(requestDocument.getDocumentUrl() != null ? requestDocument.getDocumentUrl().value() : null)
                .validationDate(requestDocument.getValidationDate() != null ? requestDocument.getValidationDate().value() : null)
                .description(requestDocument.getDescription() != null ? requestDocument.getDescription().value() : null)
                .build();
    }


    public static RequestDocument to(RestRequestDocument restRequestDocument,
                                     CitizenRepository citizenRepository,
                                     UserRepository userRepository) {

       RequestDocumentBuilder requestDocumentBuilder = RequestDocumentBuilder.requestDocument();
        if (restRequestDocument == null) {
            return null;
        }
        if (restRequestDocument.validatorPublicId() != null) {
            requestDocumentBuilder.validator(User.withPublicId(restRequestDocument.validatorPublicId,userRepository));
        }
        if (restRequestDocument.documentUrl() != null) {
            requestDocumentBuilder.documentUrl(new RequestDocumentUrl(restRequestDocument.documentUrl));
        }


        return requestDocumentBuilder
                .publicId(restRequestDocument.publicId() != null ? new RequestDocumentPublicId(restRequestDocument.publicId()) : null)
                .type(restRequestDocument.type() != null ? new RequestDocumentType(restRequestDocument.type()) : null)
                .status(restRequestDocument.status() != null ? restRequestDocument.status() : new RequestDocumentStatus(ERequestDocumentStatus.PENDING)) // par défaut PENDING                .attachments(restRequestDocument.attachments() != null ? new RequestDocumentUrl(restRequestDocument.attachments()) : null)
                .motif(restRequestDocument.motif() != null ? new RequestDocumentMotif(restRequestDocument.motif()) : null)
                .creationDocumentDate( restRequestDocument.creationDate() != null
                        ? new RequestDocumentCreationDate(restRequestDocument.creationDate())
                        : new RequestDocumentCreationDate(Instant.now()))
                .citizen(Citizen.withPublicId(restRequestDocument.citizenPublicId(),citizenRepository))
                .creator(User.withPublicId(restRequestDocument.creatorPublicId,userRepository))
                .validationDate(restRequestDocument.validationDate() != null ? new RequestDocumentValidationDate(restRequestDocument.validationDate()) : null)
                .documentUrl(restRequestDocument.documentUrl() != null ? new RequestDocumentUrl(restRequestDocument.documentUrl()) : null)
                .description(restRequestDocument.description() != null ? new RequestDocumentDescription(restRequestDocument.description()) : null)
                .build();
    }

    public static RequestDocument update(RestRequestDocument restRequestDocument, String documentUrl,
                                         CitizenRepository citizenRepository,
                                         UserRepository userRepository){
        RequestDocumentBuilder requestDocumentBuilder = RequestDocumentBuilder.requestDocument();
        return requestDocumentBuilder
                .publicId(restRequestDocument.publicId() != null ? new RequestDocumentPublicId(restRequestDocument.publicId()) : null)
                .type(restRequestDocument.type() != null ? new RequestDocumentType(restRequestDocument.type()) : null)
                .status(restRequestDocument.status() != null ? restRequestDocument.status() : new RequestDocumentStatus(ERequestDocumentStatus.PENDING)) // par défaut PENDING                .attachments(restRequestDocument.attachments() != null ? new RequestDocumentUrl(restRequestDocument.attachments()) : null)
                .motif(restRequestDocument.motif() != null ? new RequestDocumentMotif(restRequestDocument.motif()) : null)
                .creationDocumentDate( restRequestDocument.creationDate() != null
                        ? new RequestDocumentCreationDate(restRequestDocument.creationDate())
                        : new RequestDocumentCreationDate(Instant.now()))
                .citizen(Citizen.withPublicId(restRequestDocument.citizenPublicId(),citizenRepository))
                .creator(User.withPublicId(restRequestDocument.creatorPublicId,userRepository))
                .validationDate(restRequestDocument.validationDate() != null ? new RequestDocumentValidationDate(restRequestDocument.validationDate()) : null)
                .documentUrl(restRequestDocument.documentUrl() != null ? new RequestDocumentUrl(documentUrl) : null)
                .description(restRequestDocument.description() != null ? new RequestDocumentDescription(restRequestDocument.description()) : null)
                .build();
    }


}
