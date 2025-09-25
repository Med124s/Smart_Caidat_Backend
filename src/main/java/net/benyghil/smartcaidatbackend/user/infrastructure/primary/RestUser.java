package net.benyghil.smartcaidatbackend.user.infrastructure.primary;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.primary.RestCitizen;
import net.benyghil.smartcaidatbackend.citizen.infrastructure.primary.RestCitizenBuilder;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.UserBuilder;
import net.benyghil.smartcaidatbackend.user.domain.vo.*;
import org.jilt.Builder;
import java.util.Set;
import java.util.UUID;

@Builder
public record RestUser(UUID publicId,
                       String firstName,
                       String lastName,
                       String email,
                       String imageUrl,
                       Set<RestAuthority> authorities,
                       String password ) {

    static RestUser from(User user) {
        RestUserBuilder restUserBuilder = RestUserBuilder.restUser();

        if(user.getImageUrl() != null) {
            restUserBuilder.imageUrl(user.getImageUrl().value());
        }

        return restUserBuilder
                .email(user.getEmail().value())
                .firstName(user.getFirstname().value())
                .lastName(user.getLastName().value())
                .publicId(user.getUserPublicId().value())
                .authorities(RestAuthority.fromSet(user.getAuthorities()))
                //.password(user.getPassword().value())
                .build();
    }

    public RestUser withImageUrl(String newImageUrl) {
        return RestUserBuilder.restUser()
                .publicId(this.publicId)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .email(this.email)
                .imageUrl(newImageUrl)
                .build();
    }

    static User to (RestUser restUser) {
        UserBuilder userBuilder = UserBuilder.user();
        if(restUser.imageUrl != null) {
            userBuilder.imageUrl(new UserImageUrl(restUser.imageUrl));
        }
        // ✅ Gérer null avec UUID.randomUUID()
        UUID userId = (restUser.publicId != null) ? restUser.publicId : UUID.randomUUID();
        userBuilder.userPublicId(new UserPublicId(userId));


        User user = userBuilder
                .email(new UserEmail(restUser.email))
                .firstname(new UserFirstname(restUser.firstName))
                .lastName(new UserLastName(restUser.lastName))
                .userPublicId(new UserPublicId(userId))
                .authorities(RestAuthority.toSet(restUser.authorities))
                .password(new UserPassword(restUser.password))
                .build();

        System.out.println("*** CASTING REST USER TO  USER ***");
        System.out.println(user);

        return user;
    }

    }



