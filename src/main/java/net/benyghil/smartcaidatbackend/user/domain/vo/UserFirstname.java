package net.benyghil.smartcaidatbackend.user.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record UserFirstname(String value) {

    public UserFirstname {
        Assert.field(value, value).maxLength(255);
    }
}
