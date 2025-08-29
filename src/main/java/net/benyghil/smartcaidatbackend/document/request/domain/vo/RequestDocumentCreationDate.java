package net.benyghil.smartcaidatbackend.document.request.domain.vo;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

import java.time.Instant;

public record RequestDocumentCreationDate(Instant value) {
    public RequestDocumentCreationDate {
        Assert.field(String.valueOf(value), "creation_date").notNull();
    }
}