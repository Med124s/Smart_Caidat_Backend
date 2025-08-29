package net.benyghil.smartcaidatbackend.user.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record UserPassword(String value) {

    public UserPassword {
        Assert.field(value, value).maxLength(255);
    }
}
