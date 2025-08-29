package net.benyghil.smartcaidatbackend.document.request.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record RequestDocumentAttachments(String value) {

    public RequestDocumentAttachments {
        if (value != null) {
            Assert.field(value, "attachments").maxLength(10000);
            // ممكن هنا تضيف تحقق صيغة JSON صالح (لو تحب)
        }
    }
}
