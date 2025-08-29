package net.benyghil.smartcaidatbackend.user.domain.vo;


import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record AuthorityName(String name) {

    public AuthorityName {
        Assert.field("name", name).notNull();
    }
}
