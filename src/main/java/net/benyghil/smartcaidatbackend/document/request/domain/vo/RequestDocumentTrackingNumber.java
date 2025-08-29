package net.benyghil.smartcaidatbackend.document.request.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record RequestDocumentTrackingNumber(String value) {

    public RequestDocumentTrackingNumber {
        Assert.field(value, "trackingNumber").notNull().maxLength(100);
        // إذا عندك صيغة معينة ممكن تتحقق منها هنا
    }
}
