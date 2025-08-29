package net.benyghil.smartcaidatbackend.document.request.domain.aggregate;

import java.util.UUID;

public class TrackingNumberGenerator {
    public static String generate() {
        String base = UUID.randomUUID().toString().replace("-", "")
                + UUID.randomUUID().toString().replace("-", "");
        // On s'assure qu'il y a au moins 100 caractères
        if (base.length() < 100) {
            base = base + "0".repeat(100 - base.length());
        }
        return base.substring(0, 100);
    }
}
