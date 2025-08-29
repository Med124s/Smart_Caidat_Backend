package net.benyghil.smartcaidatbackend.document.request.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

import java.time.Instant;

public record RequestDocumentValidationDate(Instant value) {
    public RequestDocumentValidationDate {

    }
}
