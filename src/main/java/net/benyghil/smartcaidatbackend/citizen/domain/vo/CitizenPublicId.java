package net.benyghil.smartcaidatbackend.citizen.domain.vo;


import org.springframework.util.Assert;

import java.util.UUID;

public record CitizenPublicId(UUID value) {
    public CitizenPublicId {
        Assert.notNull(value, "value cannot be null");
    }
}
