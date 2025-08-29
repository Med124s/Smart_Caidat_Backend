package net.benyghil.smartcaidatbackend.user.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record UserLastName(String value) {

    public UserLastName {
        Assert.field(value, value).maxLength(255);
    }
}
