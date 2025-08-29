package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record CitizenImageUrl(String value) {

    public CitizenImageUrl {
        Assert.field(value, value).maxLength(255);
    }
}
