package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record CitizenAddress(String value) {

    public CitizenAddress {
        Assert.field(value, value).maxLength(255);
    }
}
