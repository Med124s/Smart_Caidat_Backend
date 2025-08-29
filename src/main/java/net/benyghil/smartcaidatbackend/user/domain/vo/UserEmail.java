package net.benyghil.smartcaidatbackend.user.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record UserEmail(String value) {

    public UserEmail {
        Assert.field(value, value).maxLength(255);
    }
}
