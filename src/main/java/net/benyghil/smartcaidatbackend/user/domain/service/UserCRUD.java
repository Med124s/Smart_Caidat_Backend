package net.benyghil.smartcaidatbackend.user.domain.service;

import jakarta.ws.rs.core.Response;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.Authority;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.AuthorityBuilder;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.User;
import net.benyghil.smartcaidatbackend.user.domain.aggregate.UserBuilder;
import net.benyghil.smartcaidatbackend.user.domain.repository.UserRepository;
import net.benyghil.smartcaidatbackend.user.domain.vo.AuthorityName;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPassword;
import net.benyghil.smartcaidatbackend.user.domain.vo.UserPublicId;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserCRUD {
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

    private final PasswordEncoder passwordEncoder;

    public UserCRUD(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


//    public String registerUser(User userCreated) {
//        // Étape 1 : Ajouter les rôles supplémentaires si ROLE_ADMIN est sélectionné
//        boolean isAdmin = userCreated.getAuthorities().stream()
//                .map(Authority::getName)
//                .map(AuthorityName::name)
//                .anyMatch(role -> role.equals("ROLE_ADMIN"));
//
//        if (isAdmin) {
//            userCreated.getAuthorities().add(
//                    AuthorityBuilder.authority().name(new AuthorityName("ROLE_AGENT_AUTHORITY")).build()
//            );
//            userCreated.getAuthorities().add(
//                    AuthorityBuilder.authority().name(new AuthorityName("ROLE_SECRETARY")).build()
//            );
//        }
//
//        // Étape 2 : Connexion à Keycloak
//        Keycloak keycloak = KeycloakBuilder.builder()
//                .serverUrl(serverUrl)
//                .realm(realm)
//                .clientId(clientId)
//                .username(adminUsername)
//                .password(adminPassword)
//                .grantType(OAuth2Constants.PASSWORD)
//                .build();
//
//        // Étape 3 : Préparer les infos de l'utilisateur
//        UserRepresentation user = new UserRepresentation();
//        user.setEnabled(true);
//        user.setUsername(userCreated.getEmail().value()); // username = email
//        user.setEmail(userCreated.getEmail().value());
//        user.setFirstName(userCreated.getFirstname().value());
//        user.setLastName(userCreated.getLastName().value());
//
//        // ✅ Utiliser le mot de passe venant du frontend
//        String password = userCreated.getPassword().value(); // méthode à ajouter dans ton domaine
//        if (password == null || password.trim().isEmpty()) {
//            throw new IllegalArgumentException("Le mot de passe est obligatoire");
//        }
//
//        CredentialRepresentation credential = new CredentialRepresentation();
//        credential.setTemporary(false);
//        credential.setType(CredentialRepresentation.PASSWORD);
//        credential.setValue(password); // tu peux rendre ça configurable
//
//        user.setCredentials(List.of(credential));
//
//        // Étape 4 : Créer l'utilisateur dans Keycloak
//        Response response = keycloak.realm(realm).users().create(user);
//
//        if (response.getStatus() != 201) {
//            System.out.println("Status: " + response.getStatus());
//            System.out.println("Response: " + response.readEntity(String.class));
//            throw new RuntimeException("Failed to create user: " + response.getStatusInfo());
//        }
//
//        // Étape 5 : Récupérer l'ID du nouvel utilisateur créé
//        String userId = keycloak.realm(realm)
//                .users()
//                .search(userCreated.getEmail().value())
//                .stream()
//                .findFirst()
//                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable dans Keycloak"))
//                .getId();
//
//        // Étape 6 : Récupérer les rôles disponibles dans le realm
//        List<RoleRepresentation> availableRoles = keycloak.realm(realm).roles().list();
//
//        // Étape 7 : Extraire les noms de rôles demandés
//        Set<String> requestedRoles = userCreated.getAuthorities().stream()
//                .map(authority -> authority.getName().name())
//                .collect(Collectors.toSet());
//
//        // Étape 8 : Filtrer les rôles à assigner
//        List<RoleRepresentation> rolesToAssign = availableRoles.stream()
//                .filter(role -> requestedRoles.contains(role.getName()))
//                .collect(Collectors.toList());
//
//        // Étape 9 : Assigner les rôles à l’utilisateur dans le realm
//        keycloak.realm(realm).users()
//                .get(userId)
//                .roles()
//                .realmLevel()
//                .add(rolesToAssign);
//
//        String hashedPassword = passwordEncoder.encode(password);
//        userCreated.setPassword(new UserPassword(hashedPassword));
//
//        // Étape 10 : Sauvegarder dans la base
//        userCreated.initFieldForSignup();
//         userRepository.save(userCreated);
//         return "BIEN SAUVGARDER";
//    }


    public User registerUser(User userCreated) {
        // Étape 1 : Ajouter les rôles supplémentaires si ROLE_ADMIN est sélectionné
        boolean isAdmin = userCreated.getAuthorities().stream()
                .map(Authority::getName)
                .map(AuthorityName::name)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        if (isAdmin) {
            userCreated.getAuthorities().add(
                    AuthorityBuilder.authority().name(new AuthorityName("ROLE_EMPLOYE")).build()
            );
            userCreated.getAuthorities().add(
                    AuthorityBuilder.authority().name(new AuthorityName("ROLE_CAID")).build()
            );
        }

        System.out.println("ççççççççççççççççççççççç is ADMIN");
        System.out.println(isAdmin);

        // Étape 2 : Connexion à Keycloak
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .clientId(clientId)
                .username(adminUsername)
                .password(adminPassword)
                .grantType(OAuth2Constants.PASSWORD)
                .build();

        // Étape 3 : Préparer les infos de l'utilisateur
        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(userCreated.getEmail().value()); // username = email
        user.setEmail(userCreated.getEmail().value());
        user.setFirstName(userCreated.getFirstname().value());
        user.setLastName(userCreated.getLastName().value());

        // ✅ Utiliser le mot de passe venant du frontend
        String password = userCreated.getPassword().value(); // méthode à ajouter dans ton domaine
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire");
        }

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setTemporary(false);
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password); // tu peux rendre ça configurable

        user.setCredentials(List.of(credential));

        // Étape 4 : Créer l'utilisateur dans Keycloak
        Response response = keycloak.realm(realm).users().create(user);

        if (response.getStatus() != 201) {
            System.out.println("Status: " + response.getStatus());
            System.out.println("Response: " + response.readEntity(String.class));
            throw new RuntimeException("Failed to create user: " + response.getStatusInfo());
        }

        // Étape 5 : Récupérer l'ID du nouvel utilisateur créé
        String userId = keycloak.realm(realm)
                .users()
                .search(userCreated.getEmail().value())
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable dans Keycloak"))
                .getId();

        // Étape 6 : Récupérer les rôles disponibles dans le realm
        List<RoleRepresentation> availableRoles = keycloak.realm(realm).roles().list();

        // Étape 7 : Extraire les noms de rôles demandés
        Set<String> requestedRoles = userCreated.getAuthorities().stream()
                .map(authority -> authority.getName().name())
                .collect(Collectors.toSet());


        System.out.println("_____________roles");

        System.out.println(requestedRoles);

        // Étape 8 : Filtrer les rôles à assigner
        List<RoleRepresentation> rolesToAssign = availableRoles.stream()
                .filter(role -> requestedRoles.contains(role.getName()))
                .collect(Collectors.toList());

        // Étape 9 : Assigner les rôles à l’utilisateur dans le realm
        keycloak.realm(realm).users()
                .get(userId)
                .roles()
                .realmLevel()
                .add(rolesToAssign);

        String hashedPassword = passwordEncoder.encode(password);
        userCreated.setPassword(new UserPassword(hashedPassword));

        // Étape 10 : Sauvegarder dans la base
        userCreated.initFieldForSignup();
        userRepository.save(userCreated);
        return userCreated;
    }

    public void updateUserInKeycloakAndDb(User user) {
        // Vérifie si l'utilisateur existe déjà dans la base
        Optional<User> existingUserOpt = userRepository.getOneByPublicId(user.getUserPublicId());

        if (existingUserOpt.isEmpty()) {
            throw new RuntimeException("Utilisateur introuvable");
        }

        // Connexion à Keycloak en tant qu'admin
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm) // l’admin est toujours sur le realm master
                .clientId(clientId)
                .username(adminUsername)
                .password(adminPassword)
                .grantType(OAuth2Constants.PASSWORD)

                .build();

        // 🔍 Trouver l’utilisateur dans Keycloak (par email)
        List<UserRepresentation> foundUsers = keycloak.realm(realm)
                .users()
                .search(existingUserOpt.get().getEmail().value(), 0, 1);

        if (foundUsers.isEmpty()) {
            throw new RuntimeException("Utilisateur introuvable dans Keycloak");
        }

        UserRepresentation kcUser = foundUsers.get(0);
        String keycloakUserId = kcUser.getId();

        // ✏️ Mise à jour des infos de base
        kcUser.setFirstName(user.getFirstname().value());
        kcUser.setLastName(user.getLastName().value());
        kcUser.setEmail(user.getEmail().value());

        // ✅ Mettre à jour l’attribut imageUrl


        Map<String, List<String>> attributes = kcUser.getAttributes();
        if (attributes == null) attributes = new HashMap<>();
        if (user.getImageUrl() != null && user.getImageUrl().value() != null) {
            attributes.put("imageUrl", List.of(user.getImageUrl().value()));
        }
         else attributes.put("imageUrl", List.of(existingUserOpt.get().getImageUrl().value()));
        kcUser.setAttributes(attributes);
        // 🔁 Envoyer la mise à jour vers Keycloak
        keycloak.realm(realm).users().get(keycloakUserId).update(kcUser);

        // 🔄 Mettre à jour les rôles si nécessaires
        List<RoleRepresentation> realmRoles = keycloak.realm(realm).roles().list();
        Set<String> requestedRoles = user.getAuthorities().stream()
                .map(authority -> authority.getName().name())
                .collect(Collectors.toSet());

        // Supprimer tous les rôles actuels
        List<RoleRepresentation> rolesToRemove = keycloak.realm(realm).users()
                .get(keycloakUserId)
                .roles()
                .realmLevel()
                .listEffective();
        keycloak.realm(realm).users().get(keycloakUserId).roles().realmLevel().remove(rolesToRemove);

        // Ajouter les nouveaux rôles
        List<RoleRepresentation> rolesToAdd = realmRoles.stream()
                .filter(role -> requestedRoles.contains(role.getName()))
                .toList();
        keycloak.realm(realm).users().get(keycloakUserId).roles().realmLevel().add(rolesToAdd);

//        System.out.println("PASSWORD CHECKING RESULT:");
        if (user.getPassword() != null && user.getPassword().value() != null) {
            System.out.println("***************** TRUE PASS IS NOT NULL *****************");
            CredentialRepresentation newPasswordCred = new CredentialRepresentation();
            newPasswordCred.setTemporary(false); // false = mot de passe permanent
            newPasswordCred.setType(CredentialRepresentation.PASSWORD);
            newPasswordCred.setValue(user.getPassword().value());

            keycloak.realm(realm)
                    .users()
                    .get(keycloakUserId)
                    .resetPassword(newPasswordCred);
        }

        // ✅ Utiliser le mot de passe venant du frontend
        String password = user.getPassword().value(); // méthode à ajouter dans ton domaine
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire");
        }
        String hashedPassword = passwordEncoder.encode(password);
        user.setPassword(new UserPassword(hashedPassword));

        // 🗃️ Enfin, mettre à jour dans la base de données locale
        User existingUser = existingUserOpt.get();

        existingUser.updateFromUser(user);

        userRepository.save(existingUser);
    }

    public void deleteUsersByPublicIds(List<UUID> publicIds) {
        Keycloak keycloak = KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realm)
                .clientId(clientId)
                .username(adminUsername)
                .password(adminPassword)
                .grantType(OAuth2Constants.PASSWORD)
                .build();

        for (UUID id : publicIds) {
            Optional<User> userOpt = userRepository.getOneByPublicId(new UserPublicId(id));
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                // Supprimer dans Keycloak
                List<UserRepresentation> users = keycloak.realm(realm).users().search(user.getEmail().value());
                if (!users.isEmpty()) {
                    String kcUserId = users.get(0).getId();
                    keycloak.realm(realm).users().get(kcUserId).remove();
                }

                // Supprimer dans la base
                userRepository.delete(user);
            }
        }
    }
}
