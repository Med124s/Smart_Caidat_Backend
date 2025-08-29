package net.benyghil.smartcaidatbackend.document.request.domain.vo;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record RequestDocumentMotif(String value) {

    public RequestDocumentMotif {

     Assert.field(value, "motif").maxLength(255).notNull();
    }
}
