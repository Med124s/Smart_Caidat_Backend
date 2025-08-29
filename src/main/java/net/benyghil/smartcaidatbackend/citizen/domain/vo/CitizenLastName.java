package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record CitizenLastName(String value) {

    public CitizenLastName {
        Assert.field(value, value).maxLength(255);
    }
}
