package net.benyghil.smartcaidatbackend.citizen.domain.vo;


import org.springframework.util.Assert;

import java.util.UUID;

public record CitizenCin(String value) {
    public CitizenCin {
        Assert.notNull(value, "value cannot be null");
    }
}
