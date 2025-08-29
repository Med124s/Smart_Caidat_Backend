package net.benyghil.smartcaidatbackend.document.request.domain.vo;

import net.benyghil.smartcaidatbackend.document.request.infrastructure.secondary.entity.ERequestDocumentStatus;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record RequestDocumentStatus(ERequestDocumentStatus value) {

    public RequestDocumentStatus {
        Assert.field(String.valueOf(value), "status").notNull().maxLength(20);
    }

    public static RequestDocumentStatus fromString(String status) {
        return new RequestDocumentStatus(ERequestDocumentStatus.valueOf(status.toUpperCase()));
    }
}
