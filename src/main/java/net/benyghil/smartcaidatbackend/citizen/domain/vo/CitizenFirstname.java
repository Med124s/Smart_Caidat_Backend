package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record CitizenFirstname(String value) {

    public CitizenFirstname {
        Assert.field(value, value).maxLength(255);
    }
}
