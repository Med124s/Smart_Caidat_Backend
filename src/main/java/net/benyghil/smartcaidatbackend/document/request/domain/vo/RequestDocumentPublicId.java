package net.benyghil.smartcaidatbackend.document.request.domain.vo;

import org.springframework.util.Assert;

import java.util.UUID;

public record RequestDocumentPublicId(UUID value) {
    public RequestDocumentPublicId {
        Assert.notNull(value, "value cannot be null");
    }
}
