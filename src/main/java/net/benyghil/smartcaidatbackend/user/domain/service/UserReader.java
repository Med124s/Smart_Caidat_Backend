package net.benyghil.smartcaidatbackend.user.domain.service;


import net.benyghil.smartcaidatbackend.user.domain.aggregate.Authority;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.AuthorityBuilder;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.UserBuilder;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import net.benyghil.smartcaidatbackend.user.domain.vo.*;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class UserReader {
    private final UserRepository userRepository;
    @Value("${keycloak.admin.server-url}")
    private String serverUrl;

    @Value("${keycloak.admin.realm}")
    private String realm;

    @Value("${keycloak.admin.client-id}")
    private String clientId;

    @Value("${keycloak.admin.username}")
    private String adminUsername;

    @Value("${keycloak.admin.password}")
    private String adminPassword;


    public UserReader(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> getByEmail(UserEmail email) {
        return userRepository.getOneByEmail(email);
    }

    public List<User> getUsersByPublicId(Set<UserPublicId> publicIds) {
        return userRepository.getByPublicIds(publicIds);
    }

    public Page<User> search(Pageable pageable, String query) {
        return userRepository.search(pageable, query);
    }
    public List<User> searchInKeycloak(String query) {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .clientId(clientId)
                .username(adminUsername)
                .password(adminPassword)
                .grantType(OAuth2Constants.PASSWORD)
                .build();

        List<UserRepresentation> kcUsers = keycloak.realm(realm)
                .users()
                .search(query, 0, 100); // tu peux régler 100 comme limite raisonnable (Keycloak limite max à 100 par défaut)

        return kcUsers.stream().map(kcUser -> {
            UserBuilder builder = UserBuilder.user()
                    .firstname(new UserFirstname(kcUser.getFirstName()))
                    .lastName(new UserLastName(kcUser.getLastName()))
                    .email(new UserEmail(kcUser.getEmail()))
                    .userPublicId(new UserPublicId(UUID.randomUUID())); // placeholder

            if (kcUser.getAttributes() != null && kcUser.getAttributes().containsKey("imageUrl")) {
                builder.imageUrl(new UserImageUrl(kcUser.getAttributes().get("imageUrl").get(0)));
            }

            List<RoleRepresentation> roles = keycloak.realm(realm)
                    .users()
                    .get(kcUser.getId())
                    .roles()
                    .realmLevel()
                    .listEffective();

            Set<Authority> authorities = roles.stream()
                    .map(role -> AuthorityBuilder.authority().name(new AuthorityName(role.getName())).build())
                    .collect(Collectors.toSet());

            builder.authorities(authorities);

            return builder.build();
        }).toList();
    }

    public Optional<User> getByPublicId(UserPublicId publicId) {
        return userRepository.getOneByPublicId(publicId);
    }
}
