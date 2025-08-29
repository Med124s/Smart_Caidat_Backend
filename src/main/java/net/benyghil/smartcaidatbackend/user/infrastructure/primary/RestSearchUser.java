package net.benyghil.smartcaidatbackend.user.infrastructure.primary;

import net.benyghil.smartcaidatbackend.user.domain.aggregate.Authority;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import org.jilt.Builder;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Builder
public record RestSearchUser(String lastName,
                             String firstName,
                             String email,
                             UUID publicId,
                             String imageUrl,
                             Set<String> authorities,
                             Instant lastSeen) {

    public static RestSearchUser from(User user) {
        RestSearchUserBuilder restSearchUserBuilder = RestSearchUserBuilder.restSearchUser();

        if (user.getLastName() != null) {
            restSearchUserBuilder.lastName(user.getLastName().value());
        }

        if (user.getFirstname() != null) {
            restSearchUserBuilder.firstName(user.getFirstname().value());
        }

        if (user.getImageUrl() != null) {
            restSearchUserBuilder.imageUrl(user.getImageUrl().value());
        }
        if (user.getAuthorities() != null) {
            Set<String> roles = user.getAuthorities()
                    .stream()
                    .map(a -> a.getName().name())
                    .collect(Collectors.toSet());

            restSearchUserBuilder.authorities(roles);
        }
        if (user.getLastSeen() != null) {
            restSearchUserBuilder.lastSeen(user.getLastSeen());
        }

        return restSearchUserBuilder.email(user.getEmail().value())
                .publicId(user.getUserPublicId().value())
                .build();
    }
}
