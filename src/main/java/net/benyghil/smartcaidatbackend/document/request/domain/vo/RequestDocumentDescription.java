package net.benyghil.smartcaidatbackend.document.request.domain.vo;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record RequestDocumentDescription(String value) {
    public RequestDocumentDescription {
     Assert.field(value, "description").maxLength(255);
    }
}
