package net.benyghil.smartcaidatbackend.user.infrastructure.primary;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.Authority;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.AuthorityBuilder;
import net.benyghil.smartcaidatbackend.user.domain.vo.AuthorityName;
import org.jilt.Builder;

import java.util.Set;
import java.util.stream.Collectors;

@Builder
public record RestAuthority(String name) {

    @JsonCreator
    public static RestAuthority fromString(String name) {
        return new RestAuthority(name);
    }

    @JsonValue
    public String toValue() {
        return name;
    }

    public static Set<RestAuthority> fromSet(Set<Authority> authorities) {
        return authorities.stream()
                .map(authority -> RestAuthorityBuilder.restAuthority().name(authority.getName().name()).build())
                .collect(Collectors.toSet());
    }

    public static Set<Authority> toSet(Set<RestAuthority> restAuthorities) {
        return restAuthorities.stream()
                .map(authority -> AuthorityBuilder.authority().name(new AuthorityName(authority.name)).build())
                .collect(Collectors.toSet());
    }

}
