package net.benyghil.smartcaidatbackend.user.domain.aggregate;

import net.benyghil.smartcaidatbackend.citizen.domain.aggregate.Citizen;
import net.benyghil.smartcaidatbackend.citizen.domain.repository.CitizenRepository;
import net.benyghil.smartcaidatbackend.citizen.domain.vo.CitizenPublicId;
import net.benyghil.smartcaidatbackend.shared.error.domain.Assert;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import net.benyghil.smartcaidatbackend.user.domain.vo.*;
import net.benyghil.smartcaidatbackend.user.infrastructure.secondary.entity.UserEntity;
import org.jilt.Builder;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Builder
public class User {

    private UserLastName lastName;

    private UserFirstname firstname;

    private UserEmail email;
    private UserPassword password;

    private UserPublicId userPublicId;

    private UserImageUrl imageUrl;

    private Instant lastModifiedDate;

    private Instant createdDate;

    private Instant lastSeen;

    private Set<Authority> authorities;

    private Long dbId;

    public User(UserLastName lastName, UserFirstname firstname, UserEmail email,
                UserPassword password, UserPublicId userPublicId, UserImageUrl imageUrl, Instant lastModifiedDate,
                Instant createdDate, Instant lastSeen, Set<Authority> authorities, Long dbId) {
        assertMandatoryFields(lastName, firstname, email, authorities);
        this.lastName = lastName;
        this.firstname = firstname;
        this.email = email;
        this.password = password;
        this.userPublicId = userPublicId;
        this.imageUrl = imageUrl;
        this.lastModifiedDate = lastModifiedDate;
        this.createdDate = createdDate;
        this.lastSeen = lastSeen;
        this.authorities = authorities;
        this.dbId = dbId;
    }

    private void assertMandatoryFields(UserLastName lastName,
                                       UserFirstname firstname,
                                       UserEmail email,
                                       Set<Authority> authorities) {
        Assert.notNull("lastName", lastName);
        Assert.notNull("firstname", firstname);
        Assert.notNull("email", email);
        Assert.notNull("authorities", authorities);
    }

    public void updateFromUser(User user) {
        this.email = user.email;
        this.lastName = user.lastName;
        this.firstname = user.firstname;
        this.imageUrl = user.imageUrl;
        this.password = user.password;
    }

    public static User fromTokenAttributes(Map<String, Object> attributes, List<String> rolesFromAccessToken) {
        UserBuilder userBuilder = UserBuilder.user();

        String sub = String.valueOf(attributes.get("sub"));

        String username = null;

        if (attributes.containsKey("preferred_username")) {
            username = attributes.get("preferred_username").toString().toLowerCase();
        }

        if (attributes.containsKey("given_name")) {
            userBuilder.firstname(new UserFirstname(attributes.get("given_name").toString()));
        } else if (attributes.containsKey("nickname")) {
            userBuilder.firstname(new UserFirstname(attributes.get("nickname").toString()));
        }

        if (attributes.containsKey("family_name")) {
            userBuilder.lastName(new UserLastName(attributes.get("family_name").toString()));
        }

        if (attributes.containsKey("email")) {
            userBuilder.email(new UserEmail(attributes.get("email").toString()));
        } else if (sub.contains("|") && (username != null && username.contains("@"))) {
            userBuilder.email(new UserEmail(username));
        } else {
            userBuilder.email(new UserEmail(sub));
        }

        if (attributes.containsKey("image_url")) {
            userBuilder.imageUrl(new UserImageUrl(attributes.get("image_url").toString()));
        }

        Set<Authority> authorities = rolesFromAccessToken
                .stream()
                .map(authority -> AuthorityBuilder.authority().name(new AuthorityName(authority)).build())
                .collect(Collectors.toSet());

        userBuilder.authorities(authorities);

        return userBuilder.build();
    }

    public void initFieldForSignup() {
        this.lastSeen = Instant.now();
    }

//    public static User withPublicId(UUID publicId, UserRepository repository) {
//        return repository.getOneByPublicId(new UserPublicId(publicId))
//                .map(userData -> new User(
//                        new UserLastName(userData.getLastName().value()),
//                        new UserFirstname(userData.getFirstname().value()),
//                        new UserEmail(userData.getEmail().value()),
//                        new UserPassword(userData.getPassword().value()),
//                        new UserPublicId(userData.getUserPublicId().value()),
//                        new UserImageUrl(userData.getImageUrl().value()),
//                        userData.getLastModifiedDate(),
//                        userData.getCreatedDate(),
//                        userData.getLastSeen(),
//                        userData.getAuthorities(),
//                        userData.getDbId()
//                ))
//
//                .orElseThrow(() -> new RuntimeException("User of: "+publicId +" not found"));
//    }
public static User withPublicId(UUID publicId, UserRepository userRepository) {
    // Vérif Citizen
    Optional<User> user = userRepository.getOneByPublicId(new UserPublicId(publicId));

    System.out.println("************************************ USER ****************************");
    System.out.println(user.get().getFirstname().value());
    System.out.println(user.get().getAuthorities().stream().map(e->e.getName().name()));

    if (user.isEmpty()) {
        throw new IllegalArgumentException("Citizen with ID " + publicId + " does not exist.");
    }
    return user.get();
}
    public UserLastName getLastName() {
        return lastName;
    }

    public UserFirstname getFirstname() {
        return firstname;
    }

    public UserEmail getEmail() {
        return email;
    }

    public UserPublicId getUserPublicId() {
        return userPublicId;
    }

    public UserImageUrl getImageUrl() {
        return imageUrl;
    }

    public void setPassword(UserPassword password) {
        this.password = password;
    }

    public Instant getLastModifiedDate() {
        return lastModifiedDate;
    }

    public Instant getCreatedDate() {
        return createdDate;
    }

    public Instant getLastSeen() {
        return lastSeen;
    }

    public UserPassword getPassword() {
        return password;
    }

    public Set<Authority> getAuthorities() {
        return authorities;
    }

    public Long getDbId() {
        return dbId;
    }
}
