package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record CitizenEmail(String value) {

    public CitizenEmail {
        Assert.field(value, value).maxLength(255);
    }
}
