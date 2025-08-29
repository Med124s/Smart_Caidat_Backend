package net.benyghil.smartcaidatbackend.document.request.domain.vo;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record RequestDocumentType(String value) {
    public RequestDocumentType {
        Assert.field(value, "typeDocument").notNull().maxLength(100);
        // ممكن تضيف تحقق من القيم المقبولة إذا عندك enum مثلا
    }
}
