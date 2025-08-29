package net.benyghil.smartcaidatbackend.user.domain.vo;

import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record UserImageUrl(String value) {

    public UserImageUrl {
        Assert.field(value, value).maxLength(255);
    }
}
