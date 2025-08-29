package net.benyghil.smartcaidatbackend.user.domain.aggregate;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;
import net.benyghil.smartcaidatbackend.user.domain.vo.AuthorityName;
import org.jilt.Builder;

@Builder

public class Authority {

    private AuthorityName name;

    public Authority(AuthorityName name) {
        Assert.notNull("name", name);
        this.name = name;
    }

    public AuthorityName getName() {
        return name;
    }
}
