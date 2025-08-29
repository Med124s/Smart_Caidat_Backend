package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record CitizenPhone(String value) {

    public CitizenPhone {
        Assert.field(value, value).maxLength(255);
    }
}
