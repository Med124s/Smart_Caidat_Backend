package net.benyghil.smartcaidatbackend.citizen.domain.vo;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.MaritalStatus;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;

public record CitizenMaritalStatus(MaritalStatus value) {

    public CitizenMaritalStatus {
        Assert.field(value.name(), value.name()).maxLength(255);
    }
}
